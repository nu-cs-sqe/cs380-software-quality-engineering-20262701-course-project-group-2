package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LocationTest {

    // L1
    @Test
    public void Equals_SameInstance_ReturnTrue() {
        Location location = new Location(3, 4);

        boolean actual = location.equals(location);

        assertTrue(actual);
    }

    // L2
    @Test
    public void Equals_Null_ReturnFalse() {
        Location location = new Location(3, 4);
        Object other = null;

        boolean actual = location.equals(other);

        assertFalse(actual);
    }

    // L3
    @Test
    public void Equals_DistinctObjectsSameCoordinates_ReturnTrue() {
        assertTrue(new Location(3, 4).equals(new Location(3, 4)));
    }

    // L4
    @Test
    public void Equals_DifferentColumn_ReturnFalse() {
        assertFalse(new Location(3, 4).equals(new Location(2, 4)));
    }

    // L5
    @Test
    public void Equals_DifferentRow_ReturnFalse() {
        assertFalse(new Location(3, 4).equals(new Location(3, 5)));
    }

    // L6
    @Test
    public void Equals_NonLocation_ReturnFalse() {
        assertFalse(new Location(3, 4).equals("not a location"));
    }

    // L7
    @Test
    public void HashCode_EqualLocations_ReturnEqualHashCodes() {
        assertEquals(new Location(3, 4).hashCode(), new Location(3, 4).hashCode());
    }

    // L8
    @Test
    public void GetColumnAndRow_ZeroColumnLastRow_ReturnStoredCoordinates() {
        Location location = new Location(0, 7);
        assertEquals(0, location.getColumn());
        assertEquals(7, location.getRow());
    }

    // L9
    @Test
    public void GetColumnAndRow_LastColumnZeroRow_ReturnStoredCoordinates() {
        Location location = new Location(7, 0);
        assertEquals(7, location.getColumn());
        assertEquals(0, location.getRow());
    }

    // L10
    @Test
    public void HashCode_KnownCoordinates_ReturnHashValue() {
        assertEquals(31 * 2 + 5, new Location(2, 5).hashCode());
    }
}
