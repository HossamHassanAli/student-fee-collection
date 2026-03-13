package com.feecollection.fee.client;

import com.feecollection.fee.dto.ApiResponse;
import com.feecollection.fee.dto.StudentDTO;
import com.feecollection.fee.exception.ServiceUnavailableException;
import com.feecollection.fee.exception.StudentNotFoundException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
@Slf4j
public class StudentClient {

    private final RestTemplate restTemplate;
    private final String studentServiceUrl;

    public StudentClient(RestTemplate restTemplate,
                         @Value("${student-service.url}") String studentServiceUrl) {
        this.restTemplate = restTemplate;
        this.studentServiceUrl = studentServiceUrl;
    }

    @CircuitBreaker(name = "studentService", fallbackMethod = "getStudentByIdFallback")
    public StudentDTO getStudentById(Long studentId) {
        log.info("Fetching student with ID: {} from Student Service", studentId);
        
        String url = studentServiceUrl + "/api/v1/students/" + studentId;
        
        try {
            ResponseEntity<ApiResponse<StudentDTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<StudentDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().isSuccess()) {
                log.info("Successfully fetched student: {}", studentId);
                return response.getBody().getData();
            }
            
            throw new StudentNotFoundException("Student not found with ID: " + studentId);
            
        } catch (HttpClientErrorException.NotFound e) {
            log.error("Student not found with ID: {}", studentId);
            throw new StudentNotFoundException("Student not found with ID: " + studentId);
        }
    }

    public StudentDTO getStudentByIdFallback(Long studentId, Throwable throwable) {
        log.error("Circuit breaker fallback triggered for student ID: {}. Error: {}", 
                  studentId, throwable.getMessage());
        
        if (throwable instanceof StudentNotFoundException) {
            throw (StudentNotFoundException) throwable;
        }
        
        throw new ServiceUnavailableException("Student Service is currently unavailable. Please try again later.");
    }
}
