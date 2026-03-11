package com.example.maintenance.service;

import com.example.maintenance.domain.*;
import com.example.maintenance.dto.*;
import com.example.maintenance.repo.*;
import com.example.maintenance.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class TaskService {
	private final TaskRepository taskRepo;
	private final AppUserRepository userRepo;
	private final MaterialRequestRepository matRepo;
	private final AuditLogRepository auditRepo;
	private final CodeGenerator codeGen;
	private static final Pattern CODE_RE=Pattern.compile("^TSK-\d{6}-[A-Z]{3}$");

	private AppUser currentUser(Authentication auth) {
		return userRepo.findByUsername(auth.getName())
				.orElseThrow(() -> new NotFoundException("Current user not found"));
	}

	@Transactional
	public CreateTaskResponse create(CreateTaskRequest req, Authentication auth) {
		AppUser reporter = currentUser(auth);
		String code;
		Task task;
		int attempts = 0;
		do {
			code = codeGen.nextTaskCode();
			if (!CODE_RE.matcher(code).matches())
				throw new IllegalStateException("Generated code invalid: " + code);
			task = Task.builder().taskCode(code).title(req.title()).description(req.description())
					.priority(req.priority()).status(TaskStatus.CREATED).reporter(reporter).build();
			try {
				taskRepo.saveAndFlush(task);
			} catch (Exception e) {
				if (++attempts >= 3)
					throw e;
				else
					continue;
			}
			break;
		} while (true);
		audit(task, reporter.getUsername(), "CREATE", null, TaskStatus.CREATED.name(), null);
		return new CreateTaskResponse(code, task.getStatus());
	}

	@Transactional(readOnly = true)
	public TaskResponse fetch(String code, Authentication auth) {
		Task t = taskRepo.findByTaskCode(code).orElseThrow(() -> new NotFoundException("Task not found"));
		AppUser me = currentUser(auth);
		enforceReadAccess(t, me);
		return toDto(t);
	}

	@Transactional(readOnly = true)
	public Page<TaskResponse> search(SearchTaskRequest q, Authentication auth) {
		AppUser me = currentUser(auth);
		int page = q != null && q.page() != null ? q.page() : 0;
		int size = q != null && q.size() != null ? q.size() : 20;
		Page<Task> res = taskRepo.findAll(SearchSpecs.tasks(q, me),
				PageRequest.of(page, size, Sort.by("createdAt").descending()));
		return res.map(this::toDto);
	}

	@Transactional
	public void assign(String code, String assigneeUsername, Authentication auth) {
		Task t = mustFind(code);
		AppUser me = currentUser(auth);
		requireRole(me, Role.MANAGER);
		if (!(t.getStatus() == TaskStatus.CREATED || t.getStatus() == TaskStatus.UNDER_REVIEW))
			throw new BadRequestException("Assign allowed only from CREATED/UNDER_REVIEW");
		AppUser tech = userRepo.findByUsername(assigneeUsername)
				.orElseThrow(() -> new NotFoundException("Assignee not found"));
		if (tech.getRole() != Role.TECHNICIAN)
			throw new BadRequestException("Assignee must be TECHNICIAN");
		TaskStatus from = t.getStatus();
		t.setAssignee(tech);
		t.setApprover(me);
		t.setStatus(TaskStatus.ASSIGNED);
		audit(t, me.getUsername(), "ASSIGN", from.name(), t.getStatus().name(), "to " + tech.getUsername());
	}

	@Transactional
	public void start(String code, Authentication auth) {
		Task t = mustFind(code);
		AppUser me = currentUser(auth);
		requireRole(me, Role.TECHNICIAN);
		requireAssignee(t, me);
		if (t.getStatus() != TaskStatus.ASSIGNED)
			throw new BadRequestException("Start allowed only from ASSIGNED");
		TaskStatus from = t.getStatus();
		t.setStatus(TaskStatus.IN_PROGRESS);
		audit(t, me.getUsername(), "START", from.name(), t.getStatus().name(), null);
	}

	@Transactional
	public void requestMaterials(String code, MaterialRequestDto dto, Authentication auth) {
		Task t = mustFind(code);
		AppUser me = currentUser(auth);
		requireRole(me, Role.TECHNICIAN);
		requireAssignee(t, me);
		if (t.getStatus() != TaskStatus.IN_PROGRESS)
			throw new BadRequestException("Request materials allowed only from IN_PROGRESS");
		TaskStatus from = t.getStatus();
		MaterialRequest mr = MaterialRequest.builder().task(t).itemsJson(dto.itemsJson())
				.status(MaterialRequest.RequestStatus.REQUESTED).requestedBy(me).build();
		matRepo.save(mr);
		t.setStatus(TaskStatus.MATERIAL_REQUESTED);
		audit(t, me.getUsername(), "REQUEST_MATERIALS", from.name(), t.getStatus().name(), dto.itemsJson());
	}

	@Transactional
	public void approveMaterials(String code, Authentication auth) {
		Task t = mustFind(code);
		AppUser me = currentUser(auth);
		requireRole(me, Role.MANAGER);
		if (t.getStatus() != TaskStatus.MATERIAL_REQUESTED)
			throw new BadRequestException("Approve allowed only from MATERIAL_REQUESTED");
		TaskStatus from = t.getStatus();
		t.setStatus(TaskStatus.MATERIAL_APPROVED);
		audit(t, me.getUsername(), "APPROVE_MATERIALS", from.name(), t.getStatus().name(), null);
		t.setStatus(TaskStatus.IN_PROGRESS);
	}

	@Transactional
	public void rejectMaterials(String code, Authentication auth) {
		Task t = mustFind(code);
		AppUser me = currentUser(auth);
		requireRole(me, Role.MANAGER);
		if (t.getStatus() != TaskStatus.MATERIAL_REQUESTED)
			throw new BadRequestException("Reject allowed only from MATERIAL_REQUESTED");
		TaskStatus from = t.getStatus();
		t.setStatus(TaskStatus.MATERIAL_REJECTED);
		audit(t, me.getUsername(), "REJECT_MATERIALS", from.name(), t.getStatus().name(), null);
	}

	@Transactional
	public void complete(String code, Authentication auth) {
		Task t = mustFind(code);
		AppUser me = currentUser(auth);
		requireRole(me, Role.TECHNICIAN);
		requireAssignee(t, me);
		if (t.getStatus() != TaskStatus.IN_PROGRESS)
			throw new BadRequestException("Complete allowed only from IN_PROGRESS");
		TaskStatus from = t.getStatus();
		t.setStatus(TaskStatus.COMPLETED);
		audit(t, me.getUsername(), "COMPLETE", from.name(), t.getStatus().name(), null);
	}

	@Transactional
	public void verify(String code, Authentication auth) {
		Task t = mustFind(code);
		AppUser me = currentUser(auth);
		requireRole(me, Role.MANAGER);
		if (t.getStatus() != TaskStatus.COMPLETED)
			throw new BadRequestException("Verify allowed only from COMPLETED");
		TaskStatus from = t.getStatus();
		t.setStatus(TaskStatus.VERIFIED);
		t.setApprover(me);
		audit(t, me.getUsername(), "VERIFY", from.name(), t.getStatus().name(), null);
	}

	private Task mustFind(String code) {
		return taskRepo.findByTaskCode(code).orElseThrow(() -> new NotFoundException("Task not found"));
	}

	private void requireRole(AppUser u, Role r) {
		if (u.getRole() != r)
			throw new ForbiddenException("Requires role " + r);
	}

	private void requireAssignee(Task t, AppUser u) {
		if (t.getAssignee() == null || !t.getAssignee().getId().equals(u.getId()))
			throw new ForbiddenException("Task not assigned to you");
	}

	private void enforceReadAccess(Task t, AppUser me) {
		if (me.getRole() == Role.MANAGER)
			return;
		if (me.getRole() == Role.USER && t.getReporter() != null && t.getReporter().getId().equals(me.getId()))
			return;
		if (me.getRole() == Role.TECHNICIAN && t.getAssignee() != null && t.getAssignee().getId().equals(me.getId()))
			return;
		throw new ForbiddenException("Not allowed to access this task");
	}

	private TaskResponse toDto(Task t) {
		return new TaskResponse(t.getTaskCode(), t.getTitle(), t.getDescription(), t.getPriority(), t.getStatus(),
				t.getReporter() != null ? t.getReporter().getUsername() : null,
				t.getAssignee() != null ? t.getAssignee().getUsername() : null, t.getCreatedAt());
	}

	private void audit(Task t, String actor, String action, String from, String to, String notes) {
		auditRepo.save(AuditLog.builder().task(t).actor(actor).action(action).fromStatus(from).toStatus(to).notes(notes)
				.build());
	}
}
