package softuni.exam.service.impl;

import com.google.gson.Gson;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import softuni.exam.models.entities.Car;
import softuni.exam.models.dto.CarImportDto;
import softuni.exam.repository.CarRepository;
import softuni.exam.repository.DealershipRepository;
import softuni.exam.service.CarService;
import softuni.exam.service.DealershipService;
import softuni.exam.util.ValidationUtilImpl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Collectors;

@Service
public class CarServiceImpl implements CarService {

    private final CarRepository repository;
    private final Gson gson;
    private final ValidationUtilImpl validator;
    private final ModelMapper modelMapper;
    private final DealershipRepository dealershipRepository;

    public CarServiceImpl(CarRepository repository, Gson gson, ValidationUtilImpl validator, ModelMapper modelMapper, DealershipService dealershipService, DealershipRepository dealershipRepository) {
        this.repository = repository;
        this.gson = gson;
        this.validator = validator;
        this.modelMapper = modelMapper;
        this.dealershipRepository = dealershipRepository;
    }

    @Override
    public boolean areImported() {
        return repository.count() > 0;
    }

    @Override
    public String readCarsFileContent() throws IOException {
        return Files.readString(Path.of("src/main/resources/files/json/cars.json"));
    }

    @Override
    public String importCars() throws IOException {
        CarImportDto[] carImportDtos = gson.fromJson(readCarsFileContent(), CarImportDto[].class);


        StringBuilder sb = new StringBuilder();
        for (CarImportDto dto : carImportDtos) {
            Car car = create(dto);

            if (car != null) {
                sb.append(String.format("Successfully imported car %s - %d km.%n",
                                car.getBrand(), car.getMileage()));
            } else {
                sb.append(String.format("Invalid car%n"));
            }
        }

        return sb.toString();
    }

    public Car create(CarImportDto dto) {
        if (!validator.isValid(dto) || repository.existsByVin(dto.getVin())) {
            return null;
        }

        if (dealershipRepository.findById(dto.getDealership()).isEmpty()) {
            return null;
        }

        Car car = modelMapper.map(dto, Car.class);
        car.setDealership(dealershipRepository.findById(dto.getDealership()).get());

        return repository.save(car);
    }



    @Override
    public String exportCars() {
        return repository.findAll().stream()
                .filter(car -> car.getCarType().name().equals("COMBI") && car.getMileage() < 100000)
                .sorted(Comparator.comparing(Car::getMileage).reversed())
                .map(car -> String.format("Brand: %s\n" +
                                "   *Mileage: %d km.\n" +
                                "   **Model: %s\n" +
                                "   ***Dealership: %s",
                        car.getBrand(),
                        car.getMileage(),
                        car.getModel(),
                        car.getDealership().getName()))
                .collect(Collectors.joining("\n"));
    }

    @Override
    public Car getCarById(Long offeringCarId) {
        return repository.findById(offeringCarId).orElse(null);
    }

    public Car getReferenceById(Long id) {
        return repository.getReferenceById(id);
    }
}
