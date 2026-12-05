package com.vbs.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.lang.model.element.NestingKind;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DisplayDto
{
    String username;
    double balance;
}
