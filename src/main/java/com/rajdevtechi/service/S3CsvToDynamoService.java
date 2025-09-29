package com.rajdevtechi.service;

import com.opencsv.CSVReaderHeaderAware;
import com.rajdevtechi.model.PopulationRow;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.WriteBatch;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import software.amazon.awssdk.enhanced.dynamodb.model.BatchWriteItemEnhancedRequest;


@Service
public class S3CsvToDynamoService {

    private final S3Client s3;
    private final DynamoDbEnhancedClient enhanced;
    private final String bucket;
    private final String key;
    private final DynamoDbTable<PopulationRow> table;

    public S3CsvToDynamoService(
            S3Client s3,
            DynamoDbEnhancedClient enhanced,
            @Value("${app.s3.bucket}") String bucket,
            @Value("${app.s3.key}") String key,
            @Value("${app.dynamodb.table}") String tableName) {
        this.s3 = s3;
        this.enhanced = enhanced;
        this.bucket = bucket;
        this.key = key; // e.g., "incoming/seed.csv" (NOT a URL)
        this.table = enhanced.table(tableName, TableSchema.fromBean(PopulationRow.class));
    }

    /** Reads the CSV from S3 and upserts up to 100 rows into DynamoDB in batches of 25. */
    public int ingestOnce() throws Exception {
        GetObjectRequest req = GetObjectRequest.builder().bucket(bucket).key(key).build();

        try (ResponseInputStream<GetObjectResponse> s = this.s3.getObject(req);
             InputStreamReader isr = new InputStreamReader(s, StandardCharsets.UTF_8);
             CSVReaderHeaderAware reader = new CSVReaderHeaderAware(isr)) {

            Map<String, String> row;
            List<PopulationRow> buffer = new ArrayList<>(25);
            int total = 0;

            while ((row = reader.readMap()) != null) {
                PopulationRow pr = toPojo(row);
                if (pr == null) continue;

                buffer.add(pr);

                if (buffer.size() == 25) {
                    batchPut(buffer);
                    total += buffer.size();
                    buffer.clear();
                    if (total >= 100) break;
                }
            }

            // Flush only up to 100 total
            if (!buffer.isEmpty() && total < 100) {
                int remaining = 100 - total;
                List<PopulationRow> toWrite = buffer.size() > remaining ? buffer.subList(0, remaining) : buffer;
                batchPut(toWrite);
                total += toWrite.size();
                buffer.clear();
            }

            System.out.println("ingestOnce total written: " + total);
            return total;
        }
    }

    private PopulationRow toPojo(Map<String, String> m) {
        Integer year   = parseInt(m, "Year");
        Integer age    = parseInt(m, "Age");
        Integer ethnic = parseInt(m, "Ethnic");
        Integer sex    = parseInt(m, "Sex");
        Integer area   = parseInt(m, "Area");
        Integer count  = parseInt(m, "count"); // may be null for invalid like "..C"

        // All key parts must be present
        if (year == null || age == null || ethnic == null || sex == null || area == null) return null;

        PopulationRow p = new PopulationRow();
        p.setYear(year);
        p.setAge(age);
        p.setEthnic(ethnic);
        p.setSex(sex);
        p.setArea(area);
        p.setCount(count);

        // Build required sort key K (String) for your table
        p.setK(String.format("Y#%d#A#%d#E#%d#S#%d", year, age, ethnic, sex));
        return p;
    }

    private Integer parseInt(Map<String, String> m, String key) {
        String v = m.get(key);
        if (v == null) v = m.get(key.toLowerCase(Locale.ROOT));
        if (v == null) v = m.get(key.toUpperCase(Locale.ROOT));
        if (v == null) return null;
        v = v.trim();
        if (v.isEmpty()) return null;
        try {
            return Integer.valueOf(v);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void batchPut(List<PopulationRow> rows) {
        // Optional debug: validate keys
        for (PopulationRow r : rows) {
            if (r.getArea() == null || r.getK() == null) {
                System.err.println("BAD KEYS -> Area=" + r.getArea() + ", K=" + r.getK() + ", row=" + r);
            }
        }

        WriteBatch.Builder<PopulationRow> wb = WriteBatch.builder(PopulationRow.class)
                .mappedTableResource(table);

        rows.forEach(r -> wb.addPutItem(i -> i.item(r)));

        BatchWriteItemEnhancedRequest req = BatchWriteItemEnhancedRequest.builder()
                .writeBatches(wb.build())
                .build();

        enhanced.batchWriteItem(req);
        System.out.println("batchPut wrote: " + rows.size());
    }
}
