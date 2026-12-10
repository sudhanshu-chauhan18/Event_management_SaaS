package com.addon.eventplatform.ticket;

import com.addon.eventplatform.common.BaseEntity;
import com.addon.eventplatform.event.Event;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * A ticket category (type) for an event — e.g. "General", "VIP", "Early Bird"
 * (Module 6). Each carries an optional capacity limit and a price; price 0 means
 * a free ticket. {@code sold} tracks how many have been issued so availability
 * and sold-out state can be computed; it is incremented at registration (Phase 8).
 */
@Entity
@Table(name = "ticket_categories")
public class TicketCategory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ticket_event"))
    private Event event;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 500)
    private String description;

    /** 0 = free; stored with 2 decimals. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;

    /** null = unlimited capacity. */
    private Integer capacity;

    /** How many tickets have been issued so far (managed server-side). */
    @Column(nullable = false)
    private int sold = 0;

    @Column(nullable = false)
    private int sortOrder;

    /** Lets an organizer disable a category without deleting it. */
    @Column(nullable = false)
    private boolean active = true;

    public TicketCategory() {
    }

    public TicketCategory(Event event, String name, BigDecimal price, Integer capacity, int sortOrder) {
        this.event = event;
        this.name = name;
        this.price = price != null ? price : BigDecimal.ZERO;
        this.capacity = capacity;
        this.sortOrder = sortOrder;
    }

    /** Tickets still available, or null when capacity is unlimited. */
    public Integer available() {
        return capacity == null ? null : Math.max(0, capacity - sold);
    }

    /** True only when a finite capacity has been fully taken. */
    public boolean isSoldOut() {
        return capacity != null && sold >= capacity;
    }

    public boolean isFree() {
        return price == null || price.signum() == 0;
    }

    // ----- getters / setters -----

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public int getSold() {
        return sold;
    }

    public void setSold(int sold) {
        this.sold = sold;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
