package com.pm.patientservice.Service;

import com.pm.patientservice.Dto.PatientDto;
import com.pm.patientservice.Dto.PatientRequestDto;
import com.pm.patientservice.Exceptions.EmailAlreadyExistsException;
import com.pm.patientservice.Exceptions.PatientNotFoundException;
import com.pm.patientservice.grpc.BillingGrpcClient;
import com.pm.patientservice.kafka.KafkaProducer;
import com.pm.patientservice.model.Patient;
import com.pm.patientservice.repository.IPatientRepository;
import io.grpc.ClientCall;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import com.pm.patientservice.Mapper.PatientMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PatientService {

    private final IPatientRepository patientRepository    ;
    private final BillingGrpcClient billingGrpcClient;
    private final KafkaProducer kafkaProducer;
    private static final Logger log = LogManager.getLogger(BillingGrpcClient.class);


    public PatientService(IPatientRepository patientRepository, BillingGrpcClient billingGrpcClient, KafkaProducer kafkaProducer) {
        this.kafkaProducer = kafkaProducer;
        this.patientRepository = patientRepository;
       this.billingGrpcClient = billingGrpcClient;
    }

    public List<PatientDto> getAllPatients(){
        List<Patient> patients = patientRepository.findAll();
       return  patients.stream().map(PatientMapper::maptoPatientDto).collect(Collectors.toList());

    }

    public PatientDto createPatient(PatientRequestDto patientRequestDto){

        if(patientRepository.existsByEmail(patientRequestDto.getEmail())){
            throw new EmailAlreadyExistsException("A Patient with this email already exists"+ patientRequestDto.getEmail());
        }

           Patient patient= PatientMapper.maptoPatient(patientRequestDto);
        Patient savedpatient= patientRepository.save(patient);

        try{
            billingGrpcClient.createBillingAccount(savedpatient.getId().toString(), savedpatient.getName(), savedpatient.getEmail());
        }catch(Exception e){
            log.error("Error creating billing account for patient id: {}", savedpatient.getId(), e);

        }

        try{
            kafkaProducer.sendEvent(savedpatient);

        }catch(Exception e){
            log.error("Error sending event to Kafka for patient id: {}", savedpatient.getId(), e);

        }




      return  PatientMapper.maptoPatientDto(savedpatient);
    }


    public PatientDto updatePatient(PatientRequestDto patientRequestDto, UUID id){

        Patient patient = patientRepository.findById(id).orElseThrow(()-> new PatientNotFoundException("Patient not Found with id"+ id));

       // if(patientRepository.existsByEmail(patientRequestDto.getEmail())){
            //throw new EmailAlreadyExistsException("A Patient with this email already exists"+ patientRequestDto.getEmail());
       // }
          patient.setName(patientRequestDto.getName());
          patient.setEmail(patientRequestDto.getEmail());
          patient.setAddress(patientRequestDto.getAddress());
          patient.setDateOfBirth(LocalDate.parse(patientRequestDto.getDateOfBirth()));

         patientRepository.save(patient);

         return PatientMapper.maptoPatientDto(patient);
    }

    public PatientDto getPatientById(UUID id){
        Patient patient= patientRepository.findById(id).orElseThrow(()-> new PatientNotFoundException("Patient not Found with id"+ id));

        return PatientMapper.maptoPatientDto(patient);
    }

    public String deletePatientById(UUID id){

        Patient patient= patientRepository.findById(id).orElseThrow(()-> new PatientNotFoundException("Patient not Found with id"+ id));

        patientRepository.deleteById(id);

        return "Patient is deleted with the id "+ id;


    }


}
