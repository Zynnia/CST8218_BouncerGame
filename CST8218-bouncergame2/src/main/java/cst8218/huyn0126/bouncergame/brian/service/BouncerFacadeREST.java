/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8218.huyn0126.bouncergame.brian.service;

import cst8218.huyn0126.bouncergame.brian.entity.Bouncer;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author Brian Student ID: 041165733 Assignment 1
 * BouncerFacadeRest - class contains various methods 
 * to perform api operations on the Bouncer.
 * Supports, post, put, get, patch, and delete operations
 * on the Bouncer entities
 */
@Stateless
@Path("cst8218.huyn0126.bouncergame.brian.entity.bouncer")
public class BouncerFacadeREST extends AbstractFacade<Bouncer> {

    @PersistenceContext(unitName = "bouncer_persistence_unit")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public BouncerFacadeREST() {
        super(Bouncer.class);
    }

    /**
     * Post - create an entity class
     * @param entity - Bouncer entity containing information to create the object
     * @param uriInfo -  base uri
     * @return 400 for invalid fields and 201 with body for sucessful creation
     */
    @POST
    @Consumes({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public Response createPost(Bouncer entity,  @Context UriInfo uriInfo) {

        //Validate the id was not provided
        if (entity.getId() != null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        
        //Assign default size if not given
        if (entity.getSize() == null) {
            entity.setSize(Bouncer.INITIAL_SIZE);
        }
        
        //Ensure all other fields are valid
        if (!entity.isValidEntity()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        
        //Create the entity
        super.create(entity);
        //Build uri location for the newly created object for the response header
        URI location = URI.create(uriInfo.getRequestUri().getPath() + "/" + entity.getId());
      
        return Response.status(Response.Status.CREATED).location(location).entity(entity).build();
    }

    /**
     * Delete a bouncer given and id
     * @param id - bouncer object to delete
     * @return 404 if id is not found in database, 204 on successful delete
     */
    @DELETE
    @Path("{id}")
    public Response remove(@PathParam("id") Long id) {
        
        Bouncer bouncerObject = super.find(id);
        if (bouncerObject == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        super.remove(super.find(id));
        
        return Response.status(Response.Status.NO_CONTENT).build();
    }
    
    /**
     * Returns a list of Bouncer given an item index
     * @param from - integer representing that starting index to return
     * @param to - integer representing the last index of the list of return item
     * @return 200 
     */
    @GET
    @Path("{from}/{to}")
    @Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public Response findRange(@PathParam("from") Integer from, @PathParam("to") Integer to) {
        List<Bouncer> bouncerObject =  super.findRange(new int[]{from, to});
        return Response.ok(bouncerObject).build();
    }

    /**
     * Get the number of objects in the database
     * @return 200 and the number of bouncers in the database
     */
    @GET
    @Path("count")
    @Produces(MediaType.TEXT_PLAIN)
    public Response countREST() {
        String objectCount = String.valueOf(super.count());
        
        return Response.ok(objectCount).build();
        
    }

    /**
     * Gets - returns a list of bouncer objects in the database
     * @return  - 200 and list of bouncer objects in database
     */
    @GET
    @Path("bouncers")
    @Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public Response  findAllObject() {
        List<Bouncer> bouncerObjects = super.findAll();
        return Response.ok(bouncerObjects).build();
    }

    /**
     * Get on a bouncer object given an id
     * @param id - id of bouncer we want to retrieve
     * @return 200 and Entity if found 404 otherwise
     */
    @GET
    @Path("bouncers/{id}")
    @Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public Response find(@PathParam("id") Long id) {
        Bouncer bouncerObject = super.find(id);

        if (bouncerObject != null) {
            return Response.ok(bouncerObject).build();
        }

        return Response.status(Response.Status.NOT_FOUND).entity("Not Found").build();
    }
    
    /**
     * Put on a bouncer of a given ID. 
     * @param id - ID of bouncer we want to change
     * @param entity - bouncer containing new information
     * @return 404 if provided id cannot be found
     *         400 for fields that do not satisfy constraints
     *         400 if Id do not match entity id
     *         204 signalling sucessful update
     */
    @PUT
    @Path("{id}")
    @Consumes({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public Response edit(@PathParam("id") Long id, Bouncer entity) {
        
        //Verify if bouncer exist based on provided id
        Bouncer bouncerObject = super.find(id);

        if (bouncerObject == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        //Verify if provided id matches entity id
        if (entity.getId() != null && !Objects.equals(entity.getId(), id)) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        
         if (entity.getId() == null) {
            entity.setId(bouncerObject.getId());
        }
         
        //Assign default value to entity for size if not provided
        if (entity.getSize() == null) {
            entity.setSize(Bouncer.INITIAL_SIZE);
        }

        if (entity.getxPosition() == null) {
            entity.setxPosition(0);
        }

        if (entity.getyPosition() == null) {
            entity.setyPosition(Bouncer.FRAME_HEIGHT);
        }

        if (entity.getySpeed() == null) {
            entity.setySpeed(0);
        }
        
        //Verify if constraints are met for an entity
        if (!entity.isValidEntity()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        
        //Edit the entity
        super.edit(entity);

        return Response.status(Response.Status.NO_CONTENT).build();
    }

    /**
     * Apply put to root bouncer
     * 
     * @return 405 - Method is not permitted to function 
     */
    @PUT
    @Path("bouncers")
    public Response updateBouncers() {
        return Response.status(Response.Status.METHOD_NOT_ALLOWED).build();
    }

    /**
     * Patch endpoint for updating specific entries in the database given an
     * id 
     * @param id - Integer referencing the bouncer to changed
     * @param entity - Bouncer containing new information to edit
     * @return 404 if provided id doesn't exist, 400 if url id doesnt match entity id
     *         400 if fields are beyond constraints. 200 on success 
     */
    @PATCH
    @Path("{id}")
    @Consumes({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public Response patchEdit(@PathParam("id") Long id, Bouncer entity) {
        Bouncer bouncerObject = super.find(id);
        
        //Verify if id is valid
        if (bouncerObject == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        
        //Check if entity id matches url id
        if (entity.getId() != null && !Objects.equals(entity.getId(), id)) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        
        //Copy missing field from the original entity to the entity we want to change
        if (entity.getId() == null) {
            entity.setId(bouncerObject.getId());
        }
        if (entity.getSize() == null) {
            entity.setSize(bouncerObject.getSize());
        }

        if (entity.getxPosition() == null) {
            entity.setxPosition(bouncerObject.getxPosition());
        }

        if (entity.getyPosition() == null) {
            entity.setyPosition(bouncerObject.getyPosition());
        }

        if (entity.getySpeed() == null) {
            entity.setySpeed(bouncerObject.getySpeed());
        }
        
        //Verify if given fields are valid
        if (!entity.isValidEntity()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        
        //Edit the entity
        super.edit(entity);

        return Response.ok().entity(entity).build();
    }

}
