package com.rajdevtechi.model;


import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;
@DynamoDbBean
public class PopulationRow {
    private Integer area;   // PK (N)
    private String k;       // SK (S)
    private Integer year, age, ethnic, sex, count;
    private String id;      // optional non-key composite id if you want to keep it

    @DynamoDbPartitionKey
    @DynamoDbAttribute("Area")
    public Integer getArea() { return area; }
    public void setArea(Integer area) { this.area = area; }

    @DynamoDbSortKey
    @DynamoDbAttribute("K")
    public String getK() { return k; }
    public void setK(String k) { this.k = k; }

    @DynamoDbAttribute("Year")   public Integer getYear() { return year; }   public void setYear(Integer year) { this.year = year; }
    @DynamoDbAttribute("Age")    public Integer getAge() { return age; }     public void setAge(Integer age) { this.age = age; }
    @DynamoDbAttribute("Ethnic") public Integer getEthnic() { return ethnic; } public void setEthnic(Integer ethnic) { this.ethnic = ethnic; }
    @DynamoDbAttribute("Sex")    public Integer getSex() { return sex; }     public void setSex(Integer sex) { this.sex = sex; }
    @DynamoDbAttribute("Count")  public Integer getCount() { return count; } public void setCount(Integer count) { this.count = count; }

    // Optional: keep a non-key "Id" attribute if you like
    @DynamoDbAttribute("Id")
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
}
