package com.example.maintenance.service;

import com.example.maintenance.domain.CodeSequence;
import com.example.maintenance.repo.CodeSequenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;

@Component
@RequiredArgsConstructor
public class CodeGenerator {
	private final CodeSequenceRepository seqRepo;
	private final SecureRandom random = new SecureRandom();

	@Transactional
	public String nextTaskCode() {
		CodeSequence seq = seqRepo.lockByName("TASK");
		if (seq == null) {
			seq = CodeSequence.builder().name("TASK").nextVal(1L).build();
			seq = seqRepo.saveAndFlush(seq);
		}
		long n = seq.getNextVal();
		seq.setNextVal(n + 1);
		seqRepo.saveAndFlush(seq);
		String mid = String.format("%06d", n);
		String suffix = randomLetters(3);
		return "TSK-" + mid + "-" + suffix;
	}

	private String randomLetters(int len) {
		StringBuilder sb = new StringBuilder(len);
		for (int i = 0; i < len; i++)
			sb.append((char) ('A' + random.nextInt(26)));
		return sb.toString();
	}
}
