package com.buildmycar.api.social;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

interface ReportRepository extends JpaRepository<Report, Long> {

	boolean existsByReporterIdAndProjectId(Long reporterId, Long projectId);

	boolean existsByReporterIdAndProfileUserId(Long reporterId, Long profileUserId);

	List<Report> findAllByOrderByIdDesc();

	void deleteByProjectId(Long projectId);

	void deleteByProfileUserId(Long profileUserId);
}
