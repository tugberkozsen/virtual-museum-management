package org.museum.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Exhibition {

    private int        exhibitionId;

    private String     title;
    private String     description;
    private String     location;
    private LocalDate  startDate;
    private LocalDate  endDate;
    private BigDecimal ticketPrice;
    private Integer    maxCapacity;
    private Integer    organizerId;
    private String     status;

    private String     organizerName;

    public Exhibition() {}

    public int         getExhibitionId()  { return exhibitionId; }
    public String      getTitle()         { return title; }
    public String      getDescription()   { return description; }
    public String      getLocation()      { return location; }
    public LocalDate   getStartDate()     { return startDate; }
    public LocalDate   getEndDate()       { return endDate; }
    public BigDecimal  getTicketPrice()   { return ticketPrice; }
    public Integer     getMaxCapacity()   { return maxCapacity; }
    public Integer     getOrganizerId()   { return organizerId; }
    public String      getStatus()        { return status; }
    public String      getOrganizerName() { return organizerName; }

    public void setExhibitionId(int v)          { this.exhibitionId  = v; }
    public void setTitle(String v)              { this.title         = v; }
    public void setDescription(String v)        { this.description   = v; }
    public void setLocation(String v)           { this.location      = v; }
    public void setStartDate(LocalDate v)       { this.startDate     = v; }
    public void setEndDate(LocalDate v)         { this.endDate       = v; }
    public void setTicketPrice(BigDecimal v)    { this.ticketPrice   = v; }
    public void setMaxCapacity(Integer v)       { this.maxCapacity   = v; }
    public void setOrganizerId(Integer v)       { this.organizerId   = v; }
    public void setStatus(String v)             { this.status        = v; }
    public void setOrganizerName(String v)      { this.organizerName = v; }

    @Override
    public String toString() {
        return "Exhibition{id=" + exhibitionId + ", title='" + title + "'}";
    }
}