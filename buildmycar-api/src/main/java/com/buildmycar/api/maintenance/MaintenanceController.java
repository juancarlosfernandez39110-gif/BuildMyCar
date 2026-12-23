package com.buildmycar.api.maintenance;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.buildmycar.api.config.CurrentUserId;

@RestController
@RequestMapping("/api")
public class MaintenanceController {

	private final MaintenanceService maintenance;

	public MaintenanceController(MaintenanceService maintenance) {
		this.maintenance = maintenance;
	}

	@GetMapping("/cars/{carId}/maintenance")
	public MaintenanceResponse ofCar(@CurrentUserId Long userId, @PathVariable Long carId) {
		return maintenance.ofCar(userId, carId);
	}

	@GetMapping("/cars/{carId}/mileage")
	public MileageResponse mileage(@CurrentUserId Long userId, @PathVariable Long carId) {
		return maintenance.mileage(userId, carId);
	}

	@PutMapping("/cars/{carId}/mileage")
	public MileageResponse updateMileage(@CurrentUserId Long userId, @PathVariable Long carId,
			@Valid @RequestBody MileageRequest request) {
		return maintenance.updateMileage(userId, carId, request);
	}

	@GetMapping("/maintenance/reminders")
	public List<CarReminderResponse> allReminders(@CurrentUserId Long userId) {
		return maintenance.allReminders(userId);
	}

	@PostMapping("/cars/{carId}/maintenance/reminders")
	@ResponseStatus(HttpStatus.CREATED)
	public ReminderResponse createReminder(@CurrentUserId Long userId, @PathVariable Long carId,
			@Valid @RequestBody ReminderRequest request) {
		return maintenance.createReminder(userId, carId, request);
	}

	@GetMapping("/maintenance/reminders/{id}")
	public ReminderResponse reminder(@CurrentUserId Long userId, @PathVariable Long id) {
		return maintenance.reminder(userId, id);
	}

	@PutMapping("/maintenance/reminders/{id}")
	public ReminderResponse updateReminder(@CurrentUserId Long userId, @PathVariable Long id,
			@Valid @RequestBody ReminderRequest request) {
		return maintenance.updateReminder(userId, id, request);
	}

	@DeleteMapping("/maintenance/reminders/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteReminder(@CurrentUserId Long userId, @PathVariable Long id) {
		maintenance.deleteReminder(userId, id);
	}

	@PostMapping("/maintenance/reminders/{id}/done")
	@ResponseStatus(HttpStatus.CREATED)
	public RecordResponse markDone(@CurrentUserId Long userId, @PathVariable Long id,
			@Valid @RequestBody DoneRequest request) {
		return maintenance.markDone(userId, id, request);
	}

	@PostMapping("/cars/{carId}/maintenance/records")
	@ResponseStatus(HttpStatus.CREATED)
	public RecordResponse createRecord(@CurrentUserId Long userId, @PathVariable Long carId,
			@Valid @RequestBody RecordRequest request) {
		return maintenance.createRecord(userId, carId, request);
	}

	@GetMapping("/maintenance/records/{id}")
	public RecordResponse record(@CurrentUserId Long userId, @PathVariable Long id) {
		return maintenance.record(userId, id);
	}

	@PutMapping("/maintenance/records/{id}")
	public RecordResponse updateRecord(@CurrentUserId Long userId, @PathVariable Long id,
			@Valid @RequestBody RecordRequest request) {
		return maintenance.updateRecord(userId, id, request);
	}

	@DeleteMapping("/maintenance/records/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteRecord(@CurrentUserId Long userId, @PathVariable Long id) {
		maintenance.deleteRecord(userId, id);
	}
}
