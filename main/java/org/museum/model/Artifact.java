package org.museum.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Artifact {

    private int        artifactId;

    private String     title;
    private String     description;
    private String     medium;
    private String     dimensions;
    private String     originCountry;
    private Integer    creationYear;
    private LocalDate  acquisitionDate;
    private String     conditionStatus;
    private boolean    isOnDisplay;
    private BigDecimal estimatedValue;
    private String     imageUrl;

    private Integer    artistId;
    private Integer    collectionId;

    private String     artistName;
    private String     collectionName;

    public Artifact() {}

    public int         getArtifactId()      { return artifactId; }
    public String      getTitle()           { return title; }
    public String      getDescription()     { return description; }
    public String      getMedium()          { return medium; }
    public String      getDimensions()      { return dimensions; }
    public String      getOriginCountry()   { return originCountry; }
    public Integer     getCreationYear()    { return creationYear; }
    public LocalDate   getAcquisitionDate() { return acquisitionDate; }
    public String      getConditionStatus() { return conditionStatus; }
    public boolean     isOnDisplay()        { return isOnDisplay; }
    public BigDecimal  getEstimatedValue()  { return estimatedValue; }
    public String      getImageUrl()        { return imageUrl; }
    public Integer     getArtistId()        { return artistId; }
    public Integer     getCollectionId()    { return collectionId; }
    public String      getArtistName()      { return artistName; }
    public String      getCollectionName()  { return collectionName; }

    public void setArtifactId(int v)            { this.artifactId      = v; }
    public void setTitle(String v)              { this.title           = v; }
    public void setDescription(String v)        { this.description     = v; }
    public void setMedium(String v)             { this.medium          = v; }
    public void setDimensions(String v)         { this.dimensions      = v; }
    public void setOriginCountry(String v)      { this.originCountry   = v; }
    public void setCreationYear(Integer v)      { this.creationYear    = v; }
    public void setAcquisitionDate(LocalDate v) { this.acquisitionDate = v; }
    public void setConditionStatus(String v)    { this.conditionStatus = v; }
    public void setOnDisplay(boolean v)         { this.isOnDisplay     = v; }
    public void setEstimatedValue(BigDecimal v) { this.estimatedValue  = v; }
    public void setImageUrl(String v)           { this.imageUrl        = v; }
    public void setArtistId(Integer v)          { this.artistId        = v; }
    public void setCollectionId(Integer v)      { this.collectionId    = v; }
    public void setArtistName(String v)         { this.artistName      = v; }
    public void setCollectionName(String v)     { this.collectionName  = v; }

    @Override
    public String toString() {
        return "Artifact{id=" + artifactId + ", title='" + title + "'}";
    }
}