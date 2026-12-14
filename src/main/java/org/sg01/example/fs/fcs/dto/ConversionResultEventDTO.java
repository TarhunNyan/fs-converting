package org.sg01.example.fs.fcs.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversionResultEventDTO {
    private String fileId;
    private String pdfPath;
    private String status;
    private String errorMessage;
}
