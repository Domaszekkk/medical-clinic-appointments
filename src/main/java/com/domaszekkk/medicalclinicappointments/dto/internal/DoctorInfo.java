package com.domaszekkk.medicalclinicappointments.dto.internal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DoctorInfo {
    private Long id;
    private String firstName;
    private String lastName;
    private String specialization;
}