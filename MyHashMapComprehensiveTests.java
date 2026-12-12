/**
 * Comprehensive test cases for MyHashMap (separate chaining). 
 * @author Ruotong Tian
 *
 * Notes:
 *  - "Aa", "BB", and "C#" all have String.hashCode() == 2112, so they are
 *    guaranteed to collide into the same bucket. "AaAa", "AaBB", "BBAa", and
 *    "BBBB" collide with each other as well.
 *  - Table sizes follow the primes array: 101, 211, 431, 863, 1733, 3467,
 *    6947, 13901, 27803, 55609, 111227, 222461. A rehash happens when
 *    numEntries / tableSize > 0.75 after an insertion.
 */
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class MyHashMapComprehensiveTests {

    // ---------- Empty map ----------

    @Test
    public void emptyMap() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertEquals(101, map.getTableSize());
        assertEquals(0.0, map.getLoadFactor(), 1e-9);
        assertEquals(0, map.computeMaxChainLength());
        assertNull(map.get("missing"));
        assertNull(map.remove("missing"));
        assertEquals("HashMap is empty.", map.toString());
        assertFalse(map.iterator().hasNext());
    }

    // ---------- put / get basics ----------

    @Test
    public void putReturnsNullForNewKeyAndOldValueForExistingKey() {
        MyMap<String, Integer> map = new MyHashMap<>();
        assertNull(map.put("one", 1));
        assertEquals(1, map.size());
        assertEquals(1, map.put("one", 11));
        assertEquals(1, map.size());
        assertEquals(11, map.get("one"));
        assertEquals(11, map.put("one", 111));
        assertEquals(111, map.get("one"));
        assertEquals(1, map.size());
    }

    @Test
    public void getMissingKeyReturnsNull() {
        MyMap<String, Integer> map = new MyHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        assertNull(map.get("c"));
        assertNull(map.get(""));
        assertEquals(2, map.size());
    }

    @Test
    public void multipleDistinctKeys() {
        MyMap<String, Integer> map = new MyHashMap<>();
        String[] keys = {"apple", "banana", "cherry", "date", "elderberry"};
        for (int i = 0; i < keys.length; i++) {
            assertNull(map.put(keys[i], i));
        }
        assertEquals(keys.length, map.size());
        for (int i = 0; i < keys.length; i++) {
            assertEquals(i, map.get(keys[i]));
        }
    }

    @Test
    public void emptyStringKey() {
        MyMap<String, Integer> map = new MyHashMap<>();
        assertNull(map.put("", 5));
        assertEquals(5, map.get(""));
        assertEquals(5, map.remove(""));
        assertNull(map.get(""));
        assertTrue(map.isEmpty());
    }

    @Test
    public void nullValueIsStoredAndFound() {
        MyMap<String, Integer> map = new MyHashMap<>();
        assertNull(map.put("k", null));
        assertEquals(1, map.size());
        assertNull(map.get("k"));          // value is null, key exists
        assertNull(map.put("k", 7));       // previous value was null
        assertEquals(7, map.get("k"));
        assertEquals(1, map.size());
    }

    // ---------- Integer keys, negative and extreme hash codes ----------

    @Test
    public void negativeAndExtremeIntegerKeys() {
        MyMap<Integer, String> map = new MyHashMap<>();
        int[] keys = {0, -1, 1, -100, 100, Integer.MAX_VALUE, Integer.MIN_VALUE,
                Integer.MIN_VALUE + 1};
        for (int k : keys) {
            assertNull(map.put(k, "v" + k));
        }
        assertEquals(keys.length, map.size());
        for (int k : keys) {
            assertEquals("v" + k, map.get(k));
        }
        for (int k : keys) {
            assertEquals("v" + k, map.remove(k));
            assertNull(map.get(k));
        }
        assertTrue(map.isEmpty());
    }

    // ---------- Collisions (all keys in one chain) ----------

    @Test
    public void collidingKeysShareOneChain() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        assertNull(map.put("Aa", 1));
        assertNull(map.put("BB", 2));
        assertNull(map.put("C#", 3));
        assertEquals(3, map.size());
        assertEquals(3, map.computeMaxChainLength());
        assertEquals(1, map.get("Aa"));
        assertEquals(2, map.get("BB"));
        assertEquals(3, map.get("C#"));
    }

    @Test
    public void updateValueInsideCollisionChain() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("Aa", 1);
        map.put("BB", 2);
        map.put("C#", 3);
        assertEquals(1, map.put("Aa", 10));   // tail or head, wherever it is
        assertEquals(2, map.put("BB", 20));
        assertEquals(3, map.put("C#", 30));
        assertEquals(3, map.size());
        assertEquals(3, map.computeMaxChainLength());
        assertEquals(10, map.get("Aa"));
        assertEquals(20, map.get("BB"));
        assertEquals(30, map.get("C#"));
    }

    @Test
    public void removeEachPositionInChain() {
        // Try removing every key first, so head, middle, and tail are all covered
        // regardless of whether insertion is at the head or the tail.
        String[] keys = {"Aa", "BB", "C#"};
        for (String toRemove : keys) {
            MyHashMap<String, Integer> map = new MyHashMap<>();
            map.put("Aa", 1);
            map.put("BB", 2);
            map.put("C#", 3);

            Integer expected = map.get(toRemove);
            assertEquals(expected, map.remove(toRemove));
            assertNull(map.get(toRemove));
            assertNull(map.remove(toRemove));
            assertEquals(2, map.size());
            assertEquals(2, map.computeMaxChainLength());

            for (String other : keys) {
                if (!other.equals(toRemove)) {
                    assertNotNull(map.get(other));
                }
            }
        }
    }

    @Test
    public void removeAllFromChainLeavesEmptyBucket() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("Aa", 1);
        map.put("BB", 2);
        map.put("C#", 3);
        assertEquals(1, map.remove("Aa"));
        assertEquals(2, map.remove("BB"));
        assertEquals(3, map.remove("C#"));
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertEquals(0, map.computeMaxChainLength());
        assertEquals("HashMap is empty.", map.toString());
    }

    @Test
    public void longerCollisionGroup() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        String[] keys = {"AaAa", "AaBB", "BBAa", "BBBB"};
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], i);
        }
        assertEquals(4, map.size());
        assertEquals(4, map.computeMaxChainLength());
        for (int i = 0; i < keys.length; i++) {
            assertEquals(i, map.get(keys[i]));
        }
    }

    @Test
    public void reinsertAfterRemoveInChain() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("Aa", 1);
        map.put("BB", 2);
        assertEquals(1, map.remove("Aa"));
        assertNull(map.put("Aa", 100));
        assertEquals(2, map.size());
        assertEquals(100, map.get("Aa"));
        assertEquals(2, map.get("BB"));
    }

    // ---------- remove basics ----------

    @Test
    public void removeReturnsValueThenNull() {
        MyMap<String, Integer> map = new MyHashMap<>();
        map.put("x", 42);
        assertEquals(42, map.remove("x"));
        assertNull(map.remove("x"));
        assertNull(map.get("x"));
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
    }

    @Test
    public void removeMissingKeyDoesNotChangeSize() {
        MyMap<String, Integer> map = new MyHashMap<>();
        map.put("a", 1);
        assertNull(map.remove("b"));
        assertEquals(1, map.size());
        assertEquals(1, map.get("a"));
    }

    @Test
    public void removeThenReinsert() {
        MyMap<String, Integer> map = new MyHashMap<>();
        map.put("k", 1);
        map.remove("k");
        assertNull(map.put("k", 2));
        assertEquals(2, map.get("k"));
        assertEquals(1, map.size());
    }

    // ---------- Rehash thresholds ----------

    @Test
    public void noRehashAtSeventyFiveEntries() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        for (int i = 1; i <= 75; i++) {   // 75 / 101 = 0.7426 <= 0.75
            map.put(String.valueOf(i), i);
        }
        assertEquals(75, map.size());
        assertEquals(101, map.getTableSize());
    }

    @Test
    public void rehashAtSeventySixEntries() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        for (int i = 1; i <= 76; i++) {   // 76 / 101 = 0.7525 > 0.75
            map.put(String.valueOf(i), i);
        }
        assertEquals(76, map.size());
        assertEquals(211, map.getTableSize());
        assertEquals(76.0 / 211, map.getLoadFactor(), 1e-9);
    }

    @Test
    public void updatingExistingKeysNeverTriggersRehash() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        for (int i = 1; i <= 75; i++) {
            map.put(String.valueOf(i), i);
        }
        for (int round = 0; round < 5; round++) {
            for (int i = 1; i <= 75; i++) {
                assertEquals(round == 0 ? i : i + round - 1,
                        map.put(String.valueOf(i), i + round));
            }
        }
        assertEquals(75, map.size());
        assertEquals(101, map.getTableSize());
    }

    @Test
    public void tableSizeProgression() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        // {entries to insert so far, expected table size}
        int[][] checkpoints = {
                {75, 101}, {76, 211},
                {158, 211}, {159, 431},
                {323, 431}, {324, 863},
                {647, 863}, {648, 1733},
                {1299, 1733}, {1300, 3467},
                {2600, 3467}, {2601, 6947},
                {5210, 6947}, {5211, 13901}
        };
        int inserted = 0;
        for (int[] cp : checkpoints) {
            while (inserted < cp[0]) {
                inserted++;
                map.put(String.valueOf(inserted), inserted);
            }
            assertEquals(cp[0], map.size());
            assertEquals(cp[1], map.getTableSize(),
                    "Wrong table size after " + cp[0] + " entries");
        }
    }

    @Test
    public void rehashPreservesAllEntries() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        int n = 2000;
        for (int i = 1; i <= n; i++) {
            map.put("key" + i, i);
        }
        assertEquals(n, map.size());
        assertEquals(3467, map.getTableSize());
        for (int i = 1; i <= n; i++) {
            assertEquals(i, map.get("key" + i));
        }
    }

    @Test
    public void rehashKeepsCollidingKeysTogether() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("Aa", 1);
        map.put("BB", 2);
        map.put("C#", 3);
        for (int i = 1; i <= 200; i++) {   // forces rehashes to 431
            map.put("filler" + i, i);
        }
        assertEquals(203, map.size());
        assertEquals(431, map.getTableSize());
        assertEquals(1, map.get("Aa"));
        assertEquals(2, map.get("BB"));
        assertEquals(3, map.get("C#"));
        assertTrue(map.computeMaxChainLength() >= 3);
    }

    @Test
    public void tableDoesNotShrinkAfterRemovals() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        for (int i = 1; i <= 1000; i++) {
            map.put(String.valueOf(i), i);
        }
        assertEquals(1733, map.getTableSize());
        for (int i = 1; i <= 1000; i++) {
            assertEquals(i, map.remove(String.valueOf(i)));
        }
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertEquals(1733, map.getTableSize());
        assertEquals(0.0, map.getLoadFactor(), 1e-9);
        assertEquals(0, map.computeMaxChainLength());
    }

    // ---------- Larger scale ----------

    @Test
    public void thousandEntriesGetPutRemove() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        for (int i = 1; i <= 1000; i++) {
            assertNull(map.put(String.valueOf(i), i));
        }
        assertEquals(1000, map.size());
        assertEquals(1733, map.getTableSize());
        for (int i = 1000; i >= 1; i--) {
            assertEquals(i, map.get(String.valueOf(i)));
        }
        // Remove only the even keys
        for (int i = 2; i <= 1000; i += 2) {
            assertEquals(i, map.remove(String.valueOf(i)));
        }
        assertEquals(500, map.size());
        for (int i = 1; i <= 1000; i++) {
            if (i % 2 == 0) {
                assertNull(map.get(String.valueOf(i)));
            } else {
                assertEquals(i, map.get(String.valueOf(i)));
            }
        }
    }

    @Test
    public void tenThousandEntriesTableSizeAndUpdates() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        for (int i = 1; i <= 10000; i++) {
            map.put(String.valueOf(i), i - 1);
        }
        assertEquals(10000, map.size());
        assertEquals(13901, map.getTableSize());
        assertEquals(10000.0 / 13901, map.getLoadFactor(), 1e-9);
        for (int i = 1; i <= 10000; i++) {
            assertEquals(i - 1, map.put(String.valueOf(i), i));
        }
        assertEquals(10000, map.size());
        assertEquals(13901, map.getTableSize());
    }

    @Test
    public void largestTableDoesNotGrowPastLastPrime() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        for (int i = 1; i <= 300000; i++) {
            map.put(String.valueOf(i), i);
        }
        assertEquals(300000, map.size());
        assertEquals(222461, map.getTableSize());   // last prime in the array
        assertEquals(300000.0 / 222461, map.getLoadFactor(), 1e-9);
        assertTrue(map.getLoadFactor() > 0.75);
        for (int i = 1; i <= 300000; i += 997) {
            assertEquals(i, map.get(String.valueOf(i)));
        }
        // Adding more keys at max table size must still work
        assertNull(map.put("one-more", -1));
        assertEquals(300001, map.size());
        assertEquals(222461, map.getTableSize());
        assertEquals(-1, map.get("one-more"));
    }

    // ---------- Iterator ----------

    @Test
    public void iteratorVisitsEveryEntryExactlyOnce() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        int n = 500;
        for (int i = 1; i <= n; i++) {
            map.put(String.valueOf(i), i);
        }
        Set<String> seen = new HashSet<>();
        int sum = 0;
        int count = 0;
        Iterator<Entry<String, Integer>> iter = map.iterator();
        while (iter.hasNext()) {
            Entry<String, Integer> e = iter.next();
            assertTrue(seen.add(e.key), "Duplicate key in iteration: " + e.key);
            sum += e.value;
            count++;
        }
        assertEquals(n, count);
        assertEquals(n * (n + 1) / 2, sum);
    }

    @Test
    public void iteratorCoversCollisionChain() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("Aa", 1);
        map.put("BB", 2);
        map.put("C#", 3);
        Set<String> keys = new HashSet<>();
        int sum = 0;
        Iterator<Entry<String, Integer>> iter = map.iterator();
        while (iter.hasNext()) {
            Entry<String, Integer> e = iter.next();
            keys.add(e.key);
            sum += e.value;
        }
        assertEquals(3, keys.size());
        assertEquals(6, sum);
    }

    @Test
    public void iteratorReflectsUpdatesAndRemovals() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        for (int i = 1; i <= 100; i++) {
            map.put(String.valueOf(i), i);
        }
        for (int i = 1; i <= 100; i++) {
            map.put(String.valueOf(i), 101 - i);   // reverse the values
        }
        for (int i = 1; i <= 50; i++) {
            map.remove(String.valueOf(i));
        }
        int count = 0;
        int sum = 0;
        Iterator<Entry<String, Integer>> iter = map.iterator();
        while (iter.hasNext()) {
            sum += iter.next().value;
            count++;
        }
        assertEquals(50, count);
        // keys 51..100 now hold values 50..1
        assertEquals(50 * 51 / 2, sum);
    }

    @Test
    public void iteratorRemoveIsUnsupported() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("a", 1);
        Iterator<Entry<String, Integer>> iter = map.iterator();
        assertThrows(UnsupportedOperationException.class, iter::remove);
    }

    // ---------- toString ----------

    @Test
    public void toStringShowsEntriesForSmallMap() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("a", 1);
        String s = map.toString();
        assertTrue(s.contains("<a, 1>"));
    }

    @Test
    public void toStringTooLarge() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        for (int i = 1; i <= 1001; i++) {
            map.put(String.valueOf(i), i);
        }
        assertEquals("HashMap too large to represent as a string.", map.toString());
    }

    // ---------- Load factor and chain length ----------

    @Test
    public void loadFactorTracksSize() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        for (int i = 1; i <= 50; i++) {
            map.put(String.valueOf(i), i);
        }
        assertEquals(50.0 / 101, map.getLoadFactor(), 1e-9);
        for (int i = 1; i <= 20; i++) {
            map.remove(String.valueOf(i));
        }
        assertEquals(30.0 / 101, map.getLoadFactor(), 1e-9);
    }

    @Test
    public void maxChainLengthIsReasonableWithGoodSpread() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        for (int i = 1; i <= 1000; i++) {
            map.put(String.valueOf(i), i);
        }
        int max = map.computeMaxChainLength();
        assertTrue(max >= 1);
        assertTrue(max <= 10, "Max chain length unexpectedly large: " + max);
    }

    // ---------- Mixed workload ----------

    @Test
    public void interleavedPutGetRemove() {
        MyHashMap<Integer, Integer> map = new MyHashMap<>();
        int expectedSize = 0;
        for (int i = 0; i < 5000; i++) {
            assertNull(map.put(i, i * 2));
            expectedSize++;
            if (i % 3 == 0) {
                assertEquals(i * 2, map.remove(i));
                expectedSize--;
            }
            if (i % 5 == 0 && i % 3 != 0) {
                assertEquals(i * 2, map.put(i, i * 3));
                assertEquals(i * 3, map.get(i));
            }
            assertEquals(expectedSize, map.size());
        }
        for (int i = 0; i < 5000; i++) {
            if (i % 3 == 0) {
                assertNull(map.get(i));
            } else if (i % 5 == 0) {
                assertEquals(i * 3, map.get(i));
            } else {
                assertEquals(i * 2, map.get(i));
            }
        }
    }
}
