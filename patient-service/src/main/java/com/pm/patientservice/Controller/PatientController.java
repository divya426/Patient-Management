package com.pm.patientservice.Controller;

import com.pm.patientservice.Dto.PatientDto;
import com.pm.patientservice.Dto.PatientRequestDto;
import com.pm.patientservice.Service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/patients")
@Tag(name = "patient", description = "API for managing the patients")

public class PatientController {

    private PatientService patientService;

    public PatientController( PatientService patientService){
        this.patientService=patientService;
    }


    @GetMapping
    @Operation(summary="get patients")
    public ResponseEntity<List<PatientDto>> getAllPatients(){
        List<PatientDto> patinetDto=patientService.getAllPatients();
        return new ResponseEntity<List<PatientDto>>(patinetDto, HttpStatus.OK);
    }

    @PostMapping
    @Operation(summary="create a patient")
    public ResponseEntity<PatientDto>   createPatient( @Valid @RequestBody PatientRequestDto patientRequestDto){
         PatientDto  newPatient= patientService.createPatient(patientRequestDto);
         return new ResponseEntity<PatientDto>(newPatient, HttpStatus.CREATED);

    }


    @PutMapping("/{id}")
    @Operation(summary="Update patient by providing id")
    public ResponseEntity<PatientDto> updatePatient(@PathVariable UUID id, @Validated({Default.class}) @RequestBody PatientRequestDto patientRequestDto ){

           PatientDto updatedPatientDto =patientService.updatePatient(patientRequestDto, id);

           return ResponseEntity.ok().body(updatedPatientDto);
    }

    @GetMapping("{id}")
    @Operation(summary="get patient by providing id")
    public ResponseEntity<PatientDto> getPatientById(@PathVariable UUID id){
        PatientDto patientDto= patientService.getPatientById(id);
        return ResponseEntity.ok().body(patientDto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary="Delete a patient by providing id")
    public ResponseEntity<String> seletePatientBYId(@PathVariable UUID id){
        String str  = patientService.deletePatientById(id);
        return ResponseEntity.noContent().build();
    }





}
