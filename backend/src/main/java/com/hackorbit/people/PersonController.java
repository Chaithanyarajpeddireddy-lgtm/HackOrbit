package com.hackorbit.people;

import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.common.api.ErrorCode;
import com.hackorbit.common.exception.ApiException;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/people")
public class PersonController {

    private final PersonRepository personRepository;

    public PersonController(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PersonDto>> getOne(@PathVariable UUID id) {
        PersonEntity person = personRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Person not found"));
        return ResponseEntity.ok(ApiResponse.ok(new PersonDto(
                person.getId(),
                person.getName(),
                person.getProfessionalTitle(),
                person.getBiography(),
                person.getOrganizationName(),
                person.getPublicProfileUrl(),
                person.getUpdatedAt()
        )));
    }

    public record PersonDto(
            UUID id,
            String name,
            String professionalTitle,
            String biography,
            String organizationName,
            String publicProfileUrl,
            Instant updatedAt
    ) {}
}
