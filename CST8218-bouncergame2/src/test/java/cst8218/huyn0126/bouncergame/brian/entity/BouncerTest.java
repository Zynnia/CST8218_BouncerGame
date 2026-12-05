package cst8218.huyn0126.bouncergame.brian.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 *
 * @author Brian Student ID: 041165733 Assignment 2
 *
 * JUnit 5 unit tests for the Bouncer entity.
 *
 * timeStep() tests check the movement rules: gravity, the maximum speed,
 * bouncing off the floor and ceiling with speed decay, and coming to rest.
 *
 * isValidEntity() tests check the validation rules using boundary values:
 * each limit is accepted, and the value just past each limit is rejected.
 * Missing (null) fields are also rejected.
 */
class BouncerTest {

    //Bouncer under test, rebuilt before every test so tests are independent
    private Bouncer bouncer;

    /**
     * Creates a new valid bouncer before each test: x = 100, y = 100,
     * ySpeed = 0, size = 20. Each test changes only the fields it needs.
     */
    @BeforeEach
    void setUp() {
        bouncer = new Bouncer();
        bouncer.setxPosition(100);
        bouncer.setyPosition(100);
        bouncer.setySpeed(0);
        bouncer.setSize(20);
    }

    // ------------------------------------------------------------------
    // timeStep(): movement rules
    // ------------------------------------------------------------------

    /**
     * A bouncer on the floor with no speed is at rest, so timeStep()
     * must not change its position or speed.
     */
    @Test
    void staysAtRestOnFloor() {
        // Arrange
        bouncer.setyPosition(Bouncer.FRAME_HEIGHT);
        bouncer.setySpeed(0);

        // Act
        bouncer.timeStep();

        // Assert
        assertEquals(Bouncer.FRAME_HEIGHT, bouncer.getyPosition());
        assertEquals(0, bouncer.getySpeed());
    }

    /**
     * Gravity adds GRAVITY_ACCEL to the speed each step, and the bouncer
     * then moves by the new speed: from y = 100 at speed 0, it ends at
     * speed 1 and y = 101.
     */
    @Test
    void gravityIncreasesFallingSpeed() {
        // Arrange (y = 100, speed = 0 from setUp)

        // Act
        bouncer.timeStep();

        // Assert
        assertEquals(Bouncer.GRAVITY_ACCEL, bouncer.getySpeed());
        assertEquals(100 + Bouncer.GRAVITY_ACCEL, bouncer.getyPosition());
    }

    /**
     * Gravity cannot push the speed past MAX_SPEED: at speed 50 the speed
     * stays 50 and the bouncer moves 50 down, from y = 100 to y = 150.
     */
    @Test
    void speedIsCappedAtMaximum() {
        // Arrange
        bouncer.setySpeed(Bouncer.MAX_SPEED);

        // Act
        bouncer.timeStep();

        // Assert
        assertEquals(Bouncer.MAX_SPEED, bouncer.getySpeed());
        assertEquals(100 + Bouncer.MAX_SPEED, bouncer.getyPosition());
    }

    /**
     * Moving past the floor clamps the bouncer to the floor and reverses
     * its speed, reduced by DECAY_RATE. From y = 495 at speed 10: gravity
     * makes the speed 11, the bouncer would reach 506, so it is placed at
     * 500 and its speed becomes -(11 - 1) = -10 (moving up).
     */
    @Test
    void bouncesOffFloorWithDecay() {
        // Arrange
        bouncer.setyPosition(495);
        bouncer.setySpeed(10);

        // Act
        bouncer.timeStep();

        // Assert
        assertEquals(Bouncer.FRAME_HEIGHT, bouncer.getyPosition());
        assertEquals(-10, bouncer.getySpeed());
    }

    /**
     * Moving past the ceiling clamps the bouncer to 0 and turns its speed
     * downward, reduced by DECAY_RATE. From y = 5 at speed -10: gravity
     * makes the speed -9, the bouncer would reach -4, so it is placed at
     * 0 and its speed becomes 9 - 1 = 8 (moving down).
     */
    @Test
    void bouncesOffCeilingWithDecay() {
        // Arrange
        bouncer.setyPosition(5);
        bouncer.setySpeed(-10);

        // Act
        bouncer.timeStep();

        // Assert
        assertEquals(0, bouncer.getyPosition());
        assertEquals(8, bouncer.getySpeed());
    }

    /**
     * Because every bounce loses speed, a dropped bouncer must eventually
     * come to rest on the floor (y = 500, speed 0). The loop is limited
     * so the test fails instead of running forever if it never stops.
     */
    @Test
    void eventuallyComesToRest() {
        // Arrange
        bouncer.setyPosition(400);
        bouncer.setySpeed(0);
        int maxSteps = 10000;

        // Act: step until the bouncer is at rest or the limit is reached
        int steps = 0;
        while (steps < maxSteps
                && !(bouncer.getyPosition() == Bouncer.FRAME_HEIGHT && bouncer.getySpeed() == 0)) {
            bouncer.timeStep();
            steps++;
        }

        // Assert
        assertEquals(Bouncer.FRAME_HEIGHT, bouncer.getyPosition());
        assertEquals(0, bouncer.getySpeed());
    }

    // ------------------------------------------------------------------
    // isValidEntity(): typical values
    // ------------------------------------------------------------------

    /**
     * The bouncer built in setUp has typical values inside every range,
     * so it must be valid.
     */
    @Test
    void acceptsTypicalValues() {
        // Arrange (values from setUp)

        // Act
        boolean actual = bouncer.isValidEntity();

        // Assert
        assertTrue(actual);
    }

    // ------------------------------------------------------------------
    // isValidEntity(): x position, valid from 0 to FRAME_WIDTH (300)
    // ------------------------------------------------------------------

    /** x = 0 is the lowest allowed x position. */
    @Test
    void acceptsMinimumX() {
        bouncer.setxPosition(0);
        assertTrue(bouncer.isValidEntity());
    }

    /** x = 300 is the highest allowed x position. */
    @Test
    void acceptsMaximumX() {
        bouncer.setxPosition(Bouncer.FRAME_WIDTH);
        assertTrue(bouncer.isValidEntity());
    }

    /** x = -1 is just below the lowest allowed x position. */
    @Test
    void rejectsXBelowMinimum() {
        bouncer.setxPosition(-1);
        assertFalse(bouncer.isValidEntity());
    }

    /** x = 301 is just above the highest allowed x position. */
    @Test
    void rejectsXAboveMaximum() {
        bouncer.setxPosition(Bouncer.FRAME_WIDTH + 1);
        assertFalse(bouncer.isValidEntity());
    }

    // ------------------------------------------------------------------
    // isValidEntity(): y position, valid from 0 to FRAME_HEIGHT (500)
    // ------------------------------------------------------------------

    /** y = 0 is the lowest allowed y position. */
    @Test
    void acceptsMinimumY() {
        bouncer.setyPosition(0);
        assertTrue(bouncer.isValidEntity());
    }

    /** y = 500 is the highest allowed y position. */
    @Test
    void acceptsMaximumY() {
        bouncer.setyPosition(Bouncer.FRAME_HEIGHT);
        assertTrue(bouncer.isValidEntity());
    }

    /** y = -1 is just below the lowest allowed y position. */
    @Test
    void rejectsYBelowMinimum() {
        bouncer.setyPosition(-1);
        assertFalse(bouncer.isValidEntity());
    }

    /** y = 501 is just above the highest allowed y position. */
    @Test
    void rejectsYAboveMaximum() {
        bouncer.setyPosition(Bouncer.FRAME_HEIGHT + 1);
        assertFalse(bouncer.isValidEntity());
    }

    // ------------------------------------------------------------------
    // isValidEntity(): y speed, valid from -MAX_SPEED (-50) to MAX_SPEED (50)
    // ------------------------------------------------------------------

    /** ySpeed = -50 is the lowest allowed speed. */
    @Test
    void acceptsMinimumSpeed() {
        bouncer.setySpeed(-Bouncer.MAX_SPEED);
        assertTrue(bouncer.isValidEntity());
    }

    /** ySpeed = 50 is the highest allowed speed. */
    @Test
    void acceptsMaximumSpeed() {
        bouncer.setySpeed(Bouncer.MAX_SPEED);
        assertTrue(bouncer.isValidEntity());
    }

    /** ySpeed = -51 is just below the lowest allowed speed. */
    @Test
    void rejectsSpeedBelowMinimum() {
        bouncer.setySpeed(-Bouncer.MAX_SPEED - 1);
        assertFalse(bouncer.isValidEntity());
    }

    /** ySpeed = 51 is just above the highest allowed speed. */
    @Test
    void rejectsSpeedAboveMaximum() {
        bouncer.setySpeed(Bouncer.MAX_SPEED + 1);
        assertFalse(bouncer.isValidEntity());
    }

    // ------------------------------------------------------------------
    // isValidEntity(): size, valid from 0 to 200
    // ------------------------------------------------------------------

    /** size = 0 is the smallest allowed size. */
    @Test
    void acceptsMinimumSize() {
        bouncer.setSize(0);
        assertTrue(bouncer.isValidEntity());
    }

    /** size = 200 is the largest allowed size. */
    @Test
    void acceptsMaximumSize() {
        bouncer.setSize(200);
        assertTrue(bouncer.isValidEntity());
    }

    /** size = -1 is just below the smallest allowed size. */
    @Test
    void rejectsSizeBelowMinimum() {
        bouncer.setSize(-1);
        assertFalse(bouncer.isValidEntity());
    }

    /** size = 201 is just above the largest allowed size. */
    @Test
    void rejectsSizeAboveMaximum() {
        bouncer.setSize(201);
        assertFalse(bouncer.isValidEntity());
    }

    // ------------------------------------------------------------------
    // isValidEntity(): missing fields
    // ------------------------------------------------------------------

    /** A bouncer with no x position is not valid. */
    @Test
    void rejectsMissingX() {
        bouncer.setxPosition(null);
        assertFalse(bouncer.isValidEntity());
    }

    /** A bouncer with no y position is not valid. */
    @Test
    void rejectsMissingY() {
        bouncer.setyPosition(null);
        assertFalse(bouncer.isValidEntity());
    }

    /** A bouncer with no y speed is not valid. */
    @Test
    void rejectsMissingSpeed() {
        bouncer.setySpeed(null);
        assertFalse(bouncer.isValidEntity());
    }

    /** A bouncer with no size is not valid. */
    @Test
    void rejectsMissingSize() {
        bouncer.setSize(null);
        assertFalse(bouncer.isValidEntity());
    }
}
