package com.rajdevtechi.model;

import com.opencsv.bean.CsvBindByName;

/**
 * Represents one row from the CSV/Excel file.
 * Columns: Year, Age, Ethnic, Sex, Area, count
 */
public class CsvRecord {

    @CsvBindByName(column = "Year")
    private Integer year;

    @CsvBindByName(column = "Age")
    private Integer age;

    @CsvBindByName(column = "Ethnic")
    private Integer ethnic;

    @CsvBindByName(column = "Sex")
    private Integer sex;

    @CsvBindByName(column = "Area")
    private Integer area;

    @CsvBindByName(column = "count")
    private Integer count;

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public Integer getEthnic() { return ethnic; }
    public void setEthnic(Integer ethnic) { this.ethnic = ethnic; }

    public Integer getSex() { return sex; }
    public void setSex(Integer sex) { this.sex = sex; }

    public Integer getArea() { return area; }
    public void setArea(Integer area) { this.area = area; }

    public Integer getCount() { return count; }
    public void setCount(Integer count) { this.count = count; }

    @Override
    public String toString() {
        return "CsvRecord{" +
                "year=" + year +
                ", age=" + age +
                ", ethnic=" + ethnic +
                ", sex=" + sex +
                ", area=" + area +
                ", count=" + count +
                '}';
    }
}
