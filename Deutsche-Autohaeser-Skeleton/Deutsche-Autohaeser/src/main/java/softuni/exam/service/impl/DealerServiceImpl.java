package softuni.exam.service.impl;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import softuni.exam.models.entities.Car;
import softuni.exam.models.entities.Dealer;

import softuni.exam.models.dto.DealerDto;
import softuni.exam.models.dto.DealerImportDto;

import softuni.exam.repository.CarRepository;
import softuni.exam.repository.DealerRepository;

import softuni.exam.service.DealerService;
import softuni.exam.util.ValidationUtil;


import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

@Service
public class DealerServiceImpl implements DealerService {

    private final DealerRepository dealerRepository;
    private final ModelMapper modelMapper;
    private final ValidationUtil validator;
    private final CarRepository carRepository;


    public DealerServiceImpl(DealerRepository dealerRepository, ModelMapper modelMapper, ValidationUtil validator, CarRepository carRepository) {
        this.dealerRepository = dealerRepository;
        this.modelMapper = modelMapper;
        this.validator = validator;
        this.carRepository = carRepository;
    }

    @Override
    public boolean areImported() {
        return dealerRepository.count() > 0;
    }

    @Override
    public String readDealersFromFile() throws IOException {
        return Files.readString(Path.of("src/main/resources/files/xml/dealers.xml"));
    }

    @Override
    public String importDealers() throws IOException, JAXBException {
        JAXBContext jaxbContext = JAXBContext.newInstance(DealerImportDto.class);
        Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
        DealerImportDto dealerImportDTO;

        try (StringReader str = new StringReader(readDealersFromFile())) {
            dealerImportDTO = (DealerImportDto) unmarshaller.unmarshal(str);
        }

        StringBuilder sb = new StringBuilder();

        for (DealerDto dto : dealerImportDTO.getDealers()) {
            Dealer dealer = create(dto);

            if (dealer != null) {
                sb.append(String.format("Successfully imported dealer %s %s",
                                dealer.getFirstName(), dealer.getLastName()))
                        .append(System.lineSeparator());
            } else {
                sb.append("Invalid dealer").append(System.lineSeparator());
            }
        }

        return sb.toString().trim();
    }


    public Dealer create(DealerDto dto) {
        if (!validator.isValid(dto)) {
            return null;
        }

        if (dto.getOfferingCar() == null) {
            return null;
        }

        Optional<Car> optionalCar = carRepository.findById(dto.getOfferingCar());
        if (optionalCar.isEmpty()) {
            return null;
        }

        boolean dealerExists = dealerRepository
                .existsByFirstNameAndLastName(dto.getFirstName(), dto.getLastName());
        if (dealerExists) {
            return null;
        }

        Dealer dealer = modelMapper.map(dto, Dealer.class);
        dealer.setId(null);
        dealer.setOfferingCar(optionalCar.get());

        return dealerRepository.save(dealer);
    }

}


