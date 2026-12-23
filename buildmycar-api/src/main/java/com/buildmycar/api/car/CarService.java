package com.buildmycar.api.car;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Todas las operaciones reciben el usuario del token y solo alcanzan sus propios coches. */
@Service
public class CarService {

	private final CarRepository cars;

	public CarService(CarRepository cars) {
		this.cars = cars;
	}

	public List<CarResponse> list(Long userId) {
		return cars.findByUserIdOrderById(userId).stream().map(CarResponse::from).toList();
	}

	public CarResponse get(Long userId, Long carId) {
		return CarResponse.from(findOwned(userId, carId));
	}

	public CarResponse create(Long userId, CarRequest request) {
		return CarResponse.from(cars.save(new Car(userId, request)));
	}

	@Transactional
	public CarResponse update(Long userId, Long carId, CarRequest request) {
		Car car = findOwned(userId, carId);
		car.update(request);
		return CarResponse.from(car);
	}

	@Transactional
	public CarResponse changeLook(Long userId, Long carId, CarLookRequest look) {
		Car car = findOwned(userId, carId);
		car.changeLook(look);
		return CarResponse.from(car);
	}

	@Transactional
	public void delete(Long userId, Long carId) {
		cars.delete(findOwned(userId, carId));
	}

	private Car findOwned(Long userId, Long carId) {
		return cars.findByIdAndUserId(carId, userId).orElseThrow(CarNotFoundException::new);
	}
}
