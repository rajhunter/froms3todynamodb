package com.rajdevtechi.controller;

import com.rajdevtechi.model.CsvRecord;
import com.rajdevtechi.service.S3CsvToDynamoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.opencsv.bean.CsvToBeanBuilder;

import java.io.InputStreamReader;
import java.util.List;

/**
 * Demonstrates two endpoints:
 * 1. POST /csv/upload  -> upload a CSV/Excel (CSV) file
 * 2. POST /csv/json    -> directly submit a JSON array of CsvRecord
 */
@RestController
@RequestMapping("/ingest")
public class IngestController {
    @Autowired
    S3CsvToDynamoService service;
    @PostMapping("/s3-to-dynamo")
    public ResponseEntity<String> run() throws Exception {
        System.out.println("S3CsvToDynamoService triggered: "+S3CsvToDynamoService.class);

        int count = service.ingestOnce();
        return ResponseEntity.ok("Upserted " + count + " rows to DynamoDB.");
    }
}

