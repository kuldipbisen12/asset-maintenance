package com.example.maintenance;

import com.example.maintenance.domain.Priority;
import com.example.maintenance.dto.CreateTaskRequest;
import com.example.maintenance.repo.TaskRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskTests {
	@Autowired
	MockMvc mvc;
	@Autowired
	ObjectMapper om;
	@Autowired
	TaskRepository tasks;
	final Pattern CODE_RE=Pattern.compile("^TSK-\d{6}-[A-Z]{3}$");

	@Test
	@WithMockUser(username = "user", roles = { "USER" })
	void createTask_generatesUniqueCode() throws Exception {
		IntStream.range(0, 10).forEach(i -> {
			try {
				var req = new CreateTaskRequest("Issue " + i, "desc", Priority.HIGH);
				var res = mvc.perform(
						post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsString(req)))
						.andExpect(status().isOk()).andReturn();
				assertThat(res.getResponse().getContentAsString()).contains("TSK-");
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		});
		var codes = tasks.findAll().stream().map(t -> t.getTaskCode()).toList();
		assertThat(codes).doesNotHaveDuplicates();
		assertThat(codes).allMatch(c -> CODE_RE.matcher(c).matches());
	}
}
