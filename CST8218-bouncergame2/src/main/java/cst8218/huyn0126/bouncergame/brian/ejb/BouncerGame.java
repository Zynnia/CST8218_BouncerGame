/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/J2EE/EJB40/SingletonEjbClass.java to edit this template
 */
package cst8218.huyn0126.bouncergame.brian.ejb;

import cst8218.huyn0126.bouncergame.brian.entity.Bouncer;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.Schedule;
import jakarta.ejb.Startup;


/**
 *
 * @author Brian
 * Student ID: 041165733
 * Assignment 1
 * 
 * Singleton Class to simulate time progress for the bouncing 
 * simulation.
 */
@Singleton
@Startup
public class BouncerGame {

    @EJB
    private BouncerFacade bouncerFacade;

    /**
     * Method simulates timestep responsible for the calls to update
     * the bouncers speed and position at each 1 second interval
     */
    @Schedule(hour = "*", minute = "*", second = "*", persistent = false)
    public void simulateTimeStep() {
        //update all the Bouncers and save changes to the database

        for (Bouncer bouncer : bouncerFacade.findAll()) {
           
            bouncer.timeStep();
            bouncerFacade.edit(bouncer);
        } 
    }
}
