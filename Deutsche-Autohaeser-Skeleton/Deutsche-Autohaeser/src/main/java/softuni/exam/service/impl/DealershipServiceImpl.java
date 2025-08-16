package softuni.exam.service.impl;

import com.google.gson.Gson;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import softuni.exam.models.entities.Dealership;
import softuni.exam.models.dto.DealershipDto;
import softuni.exam.repository.DealershipRepository;
import softuni.exam.service.DealershipService;
import softuni.exam.util.ValidationUtilImpl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class DealershipServiceImpl implements DealershipService {

    private final DealershipRepository repository;
    private final Gson gson;
    private final ValidationUtilImpl validator;
    private final ModelMapper modelMapper;

    public DealershipServiceImpl(DealershipRepository repository, Gson gson, ValidationUtilImpl validator, ModelMapper modelMapper) {
        this.repository = repository;
        this.gson = gson;
        this.validator = validator;
        this.modelMapper = modelMapper;
    }

    @Override
    public boolean areImported() {
        return repository.count() > 0;
    }

    @Override
    public String readDealershipsFromFile() throws IOException {
        return Files.readString(Path.of("src/main/resources/files/json/dealerships.json"));
    }

    @Override
    public String importDealerships() throws IOException {
        DealershipDto[] dealershipDtos = gson.fromJson(readDealershipsFromFile(), DealershipDto[].class);

        StringBuilder sb = new StringBuilder();
        for (DealershipDto dto : dealershipDtos) {
            Dealership dealership = create(dto);

            if (dealership != null) {
                sb.append(String.format("Successfully imported dealership %s", dealership.getName()))
                        .append(System.lineSeparator());
            } else {
                sb.append("Invalid dealership").append(System.lineSeparator());
            }
        }

        return sb.toString().trim();
    }

    public Dealership getReferenceById(Long id) {
        return repository.getReferenceById(id);
    }


    public Dealership create(DealershipDto dto) {
        if (!validator.isValid(dto) || repository.existsByName(dto.getName())) {
            return null;
        }

        Dealership dealership = modelMapper.map(dto, Dealership.class);

        return repository.save(dealership);
    }
}
