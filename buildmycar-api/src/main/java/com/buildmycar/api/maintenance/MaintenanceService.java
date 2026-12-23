package com.buildmycar.api.maintenance;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildmycar.api.budget.BudgetService;
import com.buildmycar.api.car.Car;
import com.buildmycar.api.car.CarNotFoundException;
import com.buildmycar.api.car.CarRepository;
import com.buildmycar.api.money.Money;

/** Todas las operaciones reciben el usuario del token y solo alcanzan el mantenimiento de sus propios coches. */
@Service
public class MaintenanceService {

	/** El día cambia a la hora de España, esté donde esté el servidor. */
	private static final ZoneId ZONE = ZoneId.of("Europe/Madrid");

	private static final Comparator<ReminderResponse> BY_URGENCY = Comparator
			.comparing(ReminderResponse::status)
			.thenComparing(ReminderResponse::dueOn, Comparator.nullsLast(Comparator.naturalOrder()))
			.thenComparing(ReminderResponse::id);

	private final CarRepository cars;
	private final CarMileageRepository mileages;
	private final MaintenanceReminderRepository reminders;
	private final MaintenanceRecordRepository records;
	private final BudgetService budgets;

	public MaintenanceService(CarRepository cars, CarMileageRepository mileages,
			MaintenanceReminderRepository reminders, MaintenanceRecordRepository records, BudgetService budgets) {
		this.cars = cars;
		this.mileages = mileages;
		this.reminders = reminders;
		this.records = records;
		this.budgets = budgets;
	}

	public MaintenanceResponse ofCar(Long userId, Long carId) {
		requireOwnedCar(userId, carId);
		MileageResponse mileage = MileageResponse.from(mileages.findById(carId).orElse(null));
		LocalDate today = today();
		List<MaintenanceRecord> done = records.findByCarIdOrderByDoneOnDescIdDesc(carId);
		BigDecimal spent = done.stream().map(MaintenanceRecord::getCost).reduce(Money.ZERO, BigDecimal::add);
		BigDecimal modifications = budgets.ofCar(userId, carId).total().spentTotal();
		return new MaintenanceResponse(mileage,
				reminders.findByCarId(carId).stream()
						.map(reminder -> ReminderResponse.from(reminder, today, mileage.km()))
						.sorted(BY_URGENCY)
						.toList(),
				done.stream().map(RecordResponse::from).toList(),
				new MaintenanceResponse.Spending(spent, modifications, spent.add(modifications)));
	}

	/** Los avisos de todos los coches del usuario, de más a menos urgente. */
	public List<CarReminderResponse> allReminders(Long userId) {
		List<MaintenanceReminder> all = reminders.findByUserId(userId);
		if (all.isEmpty()) {
			return List.of();
		}
		Map<Long, Car> owned = cars.findByUserIdOrderById(userId).stream()
				.collect(Collectors.toMap(Car::getId, Function.identity()));
		Map<Long, Integer> kilometres = mileages.findAllById(owned.keySet()).stream()
				.collect(Collectors.toMap(CarMileage::getCarId, CarMileage::getKm));
		LocalDate today = today();
		return all.stream()
				.filter(reminder -> owned.containsKey(reminder.getCarId()))
				.map(reminder -> ReminderResponse.from(reminder, today, kilometres.get(reminder.getCarId())))
				.sorted(BY_URGENCY)
				.map(reminder -> {
					Car car = owned.get(reminder.carId());
					return new CarReminderResponse(car.getBrand(), car.getModel(), reminder);
				})
				.toList();
	}

	public MileageResponse mileage(Long userId, Long carId) {
		requireOwnedCar(userId, carId);
		return MileageResponse.from(mileages.findById(carId).orElse(null));
	}

	public MileageResponse updateMileage(Long userId, Long carId, MileageRequest request) {
		requireOwnedCar(userId, carId);
		return MileageResponse.from(mileages.save(new CarMileage(carId, request.km(), today())));
	}

	public ReminderResponse reminder(Long userId, Long id) {
		return response(ownedReminder(userId, id));
	}

	public ReminderResponse createReminder(Long userId, Long carId, ReminderRequest request) {
		requireOwnedCar(userId, carId);
		return response(reminders.save(new MaintenanceReminder(carId, request)));
	}

	@Transactional
	public ReminderResponse updateReminder(Long userId, Long id, ReminderRequest request) {
		MaintenanceReminder reminder = ownedReminder(userId, id);
		reminder.update(request);
		return response(reminder);
	}

	@Transactional
	public void deleteReminder(Long userId, Long id) {
		reminders.delete(ownedReminder(userId, id));
	}

	/** Lo apunta en el historial y prepara el siguiente aviso; si no se repite, el aviso se borra. */
	@Transactional
	public RecordResponse markDone(Long userId, Long id, DoneRequest request) {
		MaintenanceReminder reminder = ownedReminder(userId, id);
		RecordResponse record = createRecord(userId, reminder.getCarId(), new RecordRequest(reminder.getType(),
				reminder.getName(), request.doneOn(), request.km(), request.cost()));
		if (!reminder.repeat(request.doneOn(), request.km())) {
			reminders.delete(reminder);
		}
		return record;
	}

	public RecordResponse record(Long userId, Long id) {
		return RecordResponse.from(ownedRecord(userId, id));
	}

	@Transactional
	public RecordResponse createRecord(Long userId, Long carId, RecordRequest request) {
		requireOwnedCar(userId, carId);
		raiseMileage(carId, request.km(), request.doneOn());
		return RecordResponse.from(records.save(new MaintenanceRecord(carId, request)));
	}

	@Transactional
	public RecordResponse updateRecord(Long userId, Long id, RecordRequest request) {
		MaintenanceRecord record = ownedRecord(userId, id);
		record.update(request);
		return RecordResponse.from(record);
	}

	@Transactional
	public void deleteRecord(Long userId, Long id) {
		records.delete(ownedRecord(userId, id));
	}

	/** Un coche no descuenta kilómetros: apuntar algo antiguo no baja los actuales. */
	private void raiseMileage(Long carId, Integer km, LocalDate day) {
		if (km != null && mileages.findById(carId).map(known -> km > known.getKm()).orElse(true)) {
			mileages.save(new CarMileage(carId, km, day));
		}
	}

	private ReminderResponse response(MaintenanceReminder reminder) {
		Integer km = mileages.findById(reminder.getCarId()).map(CarMileage::getKm).orElse(null);
		return ReminderResponse.from(reminder, today(), km);
	}

	private void requireOwnedCar(Long userId, Long carId) {
		if (!cars.existsByIdAndUserId(carId, userId)) {
			throw new CarNotFoundException();
		}
	}

	private MaintenanceReminder ownedReminder(Long userId, Long id) {
		return reminders.findOwned(id, userId)
				.orElseThrow(() -> new MaintenanceNotFoundException("No se ha encontrado el aviso"));
	}

	private MaintenanceRecord ownedRecord(Long userId, Long id) {
		return records.findOwned(id, userId)
				.orElseThrow(() -> new MaintenanceNotFoundException("No se ha encontrado el mantenimiento"));
	}

	private static LocalDate today() {
		return LocalDate.now(ZONE);
	}
}
