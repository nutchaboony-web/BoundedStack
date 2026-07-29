import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Test runner 
 */
public class BoundedStackTest {

    private static int passed = 0;
    private static int failed = 0;

    /** helper กลาง — พิมพ์ PASS/FAIL และนับผลให้เอง */
    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    public static void main(String[] args) {
        boolean assertsOn = false;
        assert assertsOn = true;
        if (!assertsOn) {
            System.out.println("WARNING: assertions disabled"
                    + " - re-run with: java -ea BoundedStackTest\n");
        }

        System.out.println("=== BoundedStack Suite ===\n");

        testCreators();
        testAdd();
        testRemove();
        testObservers();
        testProducer();
        testExposure();

        System.out.println("\n=== Summary ===");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total : " + (passed + failed));
        System.out.println(failed == 0 ? "ALL TESTS PASSED" : "SOME TESTS FAILED");

        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testCreators() {
        System.out.println("-- Creators --");

        BoundedStack empty = new BoundedStack(0);
        check("new() -> empty", empty.size() == 0);

        BoundedStack m = new BoundedStack(Arrays.asList("A", "B", "C", "D", "E"),50);
        check("new(list) -> size 5", m.size() == 5);
        check("new(list) -> contains A", m.contains("A"));

        // boundary: list ว่างคือขอบล่างที่ถูกต้อง
        BoundedStack isEmpty = new BoundedStack(new ArrayList<String>(),50);
        check("new(Empty list) -> isEmpty", isEmpty.size() == 0);

        // input ที่ผิดเงื่อนไขต้องโยน exception ไม่ใช่ปล่อยผ่าน
        boolean threwDup = false;
        try {
            new BoundedStack(Arrays.asList("A", "A"),50);
        } 
        catch (IllegalArgumentException e) {
            threwDup = true;
        }
        check("new(duplicates) -> throws IllegalArgumentException", threwDup);
        boolean threwNull = false;
        try {
            new BoundedStack(Arrays.asList("A", null),50);
        } 
        catch (IllegalArgumentException e) {
            threwNull = true;
        }
        check("new(list with null) -> throws IllegalArgumentException", threwNull);
        boolean threwNullList = false;
        try {
            new BoundedStack(null, 50);
        } 
        catch (IllegalArgumentException e) {
            threwNullList = true;
        }
        check("new(null) -> throws IllegalArgumentException", threwNullList);
    }

    private static void testAdd() {
        System.out.println("\n-- Add --");

        BoundedStack M = new BoundedStack(new ArrayList<String>(),50);
        check("add(A) -> returns true", M.add("A"));
        check("add(A) -> size 1", M.size() == 1);
        check("add(A) -> found by contains", M.contains("A"));
        M.add("B");
        M.add("C");
        check("add preserves insertion order", M.Videos().equals(Arrays.asList("A", "B", "C")));

        // ซ้ำไม่ใช่ error — คืน false เฉย ๆ
        check("add duplicate -> returns false", !M.add("A"));
        check("failed add leaves size unchanged", M.size() == 3);

        // input ที่ผิดเงื่อนไขต้องโยน exception
        boolean threwNull = false;
        
        try {
            M.add(null);
        } 
        
        catch (IllegalArgumentException e) {
            threwNull = true;
        }
        check("add(null) -> throws IllegalArgumentException", threwNull);
        check("failed adds leave BoundedStack unchanged", M.size() == 3);
        boolean threwEmpty = false;
        try {
            M.add("");
        } 
        catch (IllegalArgumentException e) {
            threwEmpty = true;
        }
        check("add(empty string) -> throws IllegalArgumentException", threwEmpty);
        // boundary: เติมจนเต็มพอดีแล้วเติมเพิ่ม
        BoundedStack full = new BoundedStack(new ArrayList<>(), 50);
        for (int i = 0; i < 50; i++) {
            full.add("video" + i);
        }
        check("can fill up to capacity", full.size() == 50);
        check("add when full -> returns false", !full.add("one more"));
        check("full BoundedStack stays at capacity", full.size() == 50);
    }

    // --- Mutator: remove ทั้งกรณีพบและไม่พบ ---
    private static void testRemove() {
        System.out.println("\n-- Remove --");

        BoundedStack m = new BoundedStack(Arrays.asList("A", "B", "C", "D", "E"),50);
        check("remove(B) -> returns true", m.remove("B"));
        check("remove -> size decreases", m.size() == 4);
        check("remove -> video is gone", !m.contains("B"));
        check("remove keeps the others in order", m.Videos().equals(Arrays.asList("A", "C", "D", "E")));

        // ลบเพลงที่ไม่มีไม่ใช่ error — คืน false เฉย ๆ
        check("remove missing video -> returns false", !m.remove("nope"));
        check("failed remove leaves size unchanged", m.size() == 4);

        // boundary: ลบจนหมด
        m.remove("A");
        m.remove("C");
        m.remove("D");
        m.remove("E");
        check("remove all -> empty", m.size() == 0);
        check("remove on empty BoundedStack -> returns false", !m.remove("A"));
    }

    // --- Observer ต้องไม่มี side effect ---
    private static void testObservers() {
        System.out.println("\n-- Observers --");

        BoundedStack m = new BoundedStack(Arrays.asList("A", "B", "C", "D", "E"),50);
        check("size reports 5", m.size() == 5);
        check("contains finds an existing video", m.contains("A"));
        check("contains rejects a missing video", !m.contains("Z"));
        check("Videos returns the full list in order", m.Videos().equals(Arrays.asList("A", "B", "C", "D", "E")));

        int before = m.size();
        m.size();
        m.contains("A");
        m.Videos();
        check("observers have no side effects", m.size() == before);
    }

    // --- Producer ต้องคืนตัวใหม่ ไม่แก้ตัวเดิม ---
    private static void testProducer() {
        System.out.println("\n-- Producer (sorted) --");

        BoundedStack original = new BoundedStack(Arrays.asList("C", "A", "D", "B"),50);
        BoundedStack sorted = original.sorted();

        // 1. ขนาดต้องเท่าเดิม
        check("sorted has the same size", sorted.size() == original.size());
        // 2. เรียงลำดับถูกต้อง
        check("sorted returns alphabetical order", sorted.Videos().equals(Arrays.asList("A", "B", "C", "D")));
        // 3. ตัวเดิมต้องไม่เปลี่ยน
        check("sorted doesn't mutate the original", original.Videos().equals(Arrays.asList("C", "A", "D", "B")));
        // 4. แก้ตัวใหม่ต้องไม่กระทบตัวเดิม
        sorted.add("E");
        check("mutating the result doesn't affect the original", original.size() == 4);
        // 5. Boundary: เรียงลำดับของลิสต์ว่าง
        BoundedStack emptySorted = new BoundedStack(new ArrayList<String>(),50).sorted();
        check("sorting an empty BoundedStack is safe", emptySorted.size() == 0);
    }
    // --- ทดสอบว่าไม่เกิด representation exposure ---
    private static void testExposure() {
        System.out.println("\n-- Representation Exposure --");

        // ขาออก: แก้ list ที่ได้จาก Videos() ต้องไม่กระทบ rep
        BoundedStack m = new BoundedStack(new ArrayList<String>(),50);
        m.add("A");
        List<String> got = m.Videos();
        got.clear();
        check("clearing result of Videos() does not affect BoundedStack",
                m.size() == 1);

        got = m.Videos();
        got.add("injected");
        check("adding to result of Videos() does not affect BoundedStack",
                m.size() == 1 && !m.contains("injected"));

        // สองครั้งต้องเป็นคนละ object
        check("Videos() returns a fresh list each call",
                m.Videos() != m.Videos());

        // ขาเข้า: แก้ list ที่ส่งให้ constructor ต้องไม่กระทบ rep
        List<String> input = new ArrayList<String>(Arrays.asList("A", "B"));
        BoundedStack p = new BoundedStack(input, 50);

        input.clear();
        check("clearing constructor argument does not affect BoundedStack",
                p.size() == 2);

        input.add("injected");
        check("adding to constructor argument does not affect BoundedStack",
                !p.contains("injected"));
    }
}
