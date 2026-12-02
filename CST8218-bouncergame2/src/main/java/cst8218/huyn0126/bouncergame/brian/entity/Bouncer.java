/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8218.huyn0126.bouncergame.brian.entity;

import jakarta.ejb.Schedule;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.io.Serializable;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

/**
 *
 * @author Brian Student ID: 041165733 Assignment 1
 * 
 * Entity class for Bouncer. Contains Setter and getters for
 * the Bouncer Entity as well as validation methods to ensure that 
 * the entity fields are within the pre-define constraints
 */
@Entity
public class Bouncer implements Serializable {

    //Shared variable across Bouncer
    public static final int FRAME_WIDTH = 300;
    public static final int FRAME_HEIGHT = 500;
    public static final int INITIAL_SIZE = 0;

    public static final int MAX_SPEED = 50;
    public static final int GRAVITY_ACCEL = 1;
    public static final int DECAY_RATE = 1;

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Min(value = 0, message = "X position cannot be negative.")
    @Max(value = FRAME_WIDTH, message = "X position is outside the frame.")
    private Integer xPosition; //Horizontal Position of the bouncer

    @Min(value = 0, message = "Y position cannot be negative")
    @Max(value = FRAME_HEIGHT, message = "Y position is outside the frame")
    private Integer yPosition; //Vertical position of the bouncer

    @Min(value = -MAX_SPEED, message = "ySpeed cannot be less than -50.")
    @Max(value = MAX_SPEED, message = "ySpeed cannot be greater than 50.")
    private Integer ySpeed; //Vertical speed of the bouncer

    @Min(value = 0, message = "Size cannot be negative.")
    @Max(value = 200, message = "Size cannot be greater than 200.")
    private Integer size; //Denote the size of the bouncer

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get the value of xPosition
     *
     * @return the value of xPosition
     */
    public Integer getxPosition() {
        return xPosition;
    }

    /**
     * Set the value of xPosition
     *
     * @param xPos the new value of xPosition
     */
    public void setxPosition(Integer xPos) {
        this.xPosition = xPos;
    }

    /**
     * Get the value of yPosition
     *
     * @return the value of yPosition
     */
    public Integer getyPosition() {
        return yPosition;
    }

    /**
     * Set the value of y Position
     *
     * @param yPos the new value of yPos
     */
    public void setyPosition(Integer yPos) {
        this.yPosition = yPos;
    }

    /**
     * Get the value of ySpeed
     *
     * @return the value of ySpeed
     */
    public Integer getySpeed() {
        return ySpeed;
    }

    /**
     * Set the value of ySpeed
     *
     * @param ySpeed the new value of ySpeed
     */
    public void setySpeed(Integer ySpeed) {
        this.ySpeed = ySpeed;
    }

    /**
     * Get the size of bouncer
     *
     * @return the value of size
     */
    public Integer getSize() {
        return size;
    }

    /**
     * Set the size of bouncer
     *
     * @param size new value of size
     */
    public void setSize(Integer size) {

        this.size = size;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Bouncer)) {
            return false;
        }
        Bouncer other = (Bouncer) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    /**
     * Updates the properties to simulate the passing of one unit of time.
     */
    @Schedule
    public void timeStep() {
        Integer varPosition; //Dummy variable for position
        Integer tempSpeed; //Dummy variable for ySpeed

        //At rest simply return
        if (yPosition == FRAME_HEIGHT && ySpeed == 0) {
            return;
        }

        //Update the speed
        tempSpeed = ySpeed + GRAVITY_ACCEL;
     
        //Verify that new speed is within constraints
        ySpeed = Math.min(tempSpeed, MAX_SPEED);
        
        //Update the position
        varPosition = yPosition + ySpeed;

        //Expected bounce update the reduce the speed and clamp position
        //to be within the frame
        if (varPosition >= FRAME_HEIGHT) {
            yPosition = FRAME_HEIGHT;
            ySpeed = -Math.max(0, Math.abs(ySpeed) - DECAY_RATE);
            
        } else if (varPosition <= 0) {
            //At the top, clamp position to 0 and update the bounce speed 
            // by the decay
            yPosition = 0;
            ySpeed = Math.max(0, Math.abs(ySpeed) - DECAY_RATE);
        } else {
            yPosition = varPosition;
        }

    }

    /**
     * Method validates if the bouncer entity is valid
     * Used for backend validation from postman request
     * @return boolean value denoting true if entity is valid false otherwise
     */
    public Boolean isValidEntity() {

        if (this.size == null || this.xPosition == null || this.yPosition == null || this.ySpeed == null) {
            return false;
        }
        if (this.size < 0 || this.size > 200) {
            return false;
        }
        if ( this.xPosition < 0 || this.xPosition > FRAME_WIDTH) {
            return false;
        }
        if (this.yPosition < 0 || this.yPosition > FRAME_HEIGHT) {
            return false;
        }
        if (this.ySpeed < -MAX_SPEED || this.ySpeed > MAX_SPEED) {
            return false;
        }

        return true;
    }

    @Override
    public String toString() {
        return "cst8218.huyn0126.bouncergame.brian.entity.Bouncer[ id=" + id + " ]";
    }

}
