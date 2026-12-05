package com.vbs.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.EmbeddedTable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateDto
{
    int id;
    String key;
    String value;
}
