import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
* Test runner 
* Test pass/fail ว่าข้อมูลใน เทสไหนผ่านหรือไม่ผ่าน
* ใช้เทส BoundedStack ในคลาสอื่น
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
        // เช็คว่าเปิด assertion (-ea) รึยัง ถ้าไม่เปิดจะเตือนไว้
        // trick คือถ้า assertion ทำงาน มันจะ execute บรรทัดข้างล่างแล้ว assertsOn เป็น true
        // ถ้าไม่เปิดจะข้ามไปเลย ค่าเลยยังเป็น false
        boolean assertsOn = false;
        assert assertsOn = true;
        if (!assertsOn) {
            System.out.println("WARNING: assertions disabled"
                    + " - re-run with: java -ea BoundedStackTest\n");
        }

        System.out.println("=== BoundedStack Suite ===\n");

        //เรียกเทสทีละส่วน
        testCreators(); // เทสตอนสร้าง
        testAdd();  // เทส add
        testRemove();// เทส remove
        testObservers();// เทสพวก getter ว่าไม่ไปแก้ค่าอะไร
        testProducer();// เทส sorted()
        testExposure();// เทสเรื่อง list หลุดออกไปแก้ได้มั้ย

        System.out.println("\n=== Sumary ===");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total : " + (passed + failed));
        System.out.println(failed == 0 ? "ALL TESTS PASSED" : "SOME TESTS FAILED");

        if (failed > 0) {
            System.exit(1);
        }
    }
    // เทสตอนสร้าง BoundedStack ทั้งแบบว่างและใส่ list แล้วก็ boundary case กับ input ผิดเงื่อนไข
    private static void testCreators() {
        System.out.println("-- Creators --");

        //สร้าง stack  capacity = 0
        BoundedStack empty = new BoundedStack(0);
        check("new() -> empty", empty.size() == 0);

        //สร้าง stack จาก list กำหนด capacity = 50
        //size ต้องเท่ากับ 5 ตามจำนวนใน list
        //ต้อง contains "A" ได้ ตรงเงื่อนไขแปลว่าข้อมูลถูกเก็บเข้าไปจริง
        BoundedStack v = new BoundedStack(Arrays.asList("A", "B", "C", "D", "E"),50);
        check("new(list) -> size 5", v.size() == 5);
        check("new(list) -> contains A", v.contains("A"));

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
        //มี null ปนอยู่ใน list
        boolean threwNull = false;
        try {
            new BoundedStack(Arrays.asList("A", null),50);
        } 
        catch (IllegalArgumentException e) {
            threwNull = true;
        }
        check("new(list with null) -> throws IllegalArgumentException", threwNull);
        
        // ส่ง list เป็น null เลย
        boolean threwNullList = false;
        try {
            new BoundedStack(null, 50);
        } 
        catch (IllegalArgumentException e) {
            threwNullList = true;
        }
        check("new(null) -> throws IllegalArgumentException", threwNullList);
    }
    // เทส add() เพิ่มปกติ เพิ่มซ้ำ เพิ่มค่าผิด แล้วก็เต็ม capacity
    private static void testAdd() {
        System.out.println("\n-- Add --");

        BoundedStack v = new BoundedStack(new ArrayList<String>(),50);
        check("add(A) -> returns true", v.add("A"));
        check("add(A) -> size 1", v.size() == 1);
        v.add("B");
        v.add("C");
        // เช็คว่าลำดับที่ใส่เข้าไปยังเหมือนเดิม ไม่ถูกสลับ
        check("add preserves insertion order", v.Videos().equals(Arrays.asList("A", "B", "C")));

        // ซ้ำไม่ใช่ error — คืน false เฉย ๆ
        check("add duplicate -> returns false", !v.add("A"));
        check("failed add leaves size unchanged", v.size() == 3);

        // input ที่ผิดเงื่อนไขต้องโยน exception
        boolean threwNull = false;
        try {
            v.add(null);
        } 
        
        catch (IllegalArgumentException e) {
            threwNull = true;
        }
        check("add(null) -> throws IllegalArgumentException", threwNull);
        
        //add sting ว่างก็ต้อง throw exception
        boolean threwEmpty = false;
        try {
            v.add("");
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

    // --- mutator: remove ทั้งกรณีพบและไม่พบ ---
    private static void testRemove() {
        System.out.println("\n-- Remove --");

        BoundedStack v = new BoundedStack(Arrays.asList("A", "B", "C", "D", "E"),50);
        check("remove(B) -> returns true", v.remove("B"));
        check("remove -> size decreases", v.size() == 4);
        check("remove -> video is gone", !v.contains("B"));
        // ลำดับของที่เหลือต้องยังเหมือนเดิม มีแค่ตัวที่ถูกลบหายไป 
        check("remove keeps the others in order", v.Videos().equals(Arrays.asList("A", "C", "D", "E")));

        // ลบเพลงที่ไม่มีไม่ใช่ error — คืน false เฉย ๆ
        check("remove missing video -> returns false", !v.remove("nope"));
        check("failed remove leaves size unchanged", v.size() == 4);

        // boundary: ลบจนหมด
        v.remove("A");
        v.remove("C");
        v.remove("D");
        v.remove("E");
        check("remove all -> empty", v.size() == 0);
        check("remove on empty BoundedStack -> returns false", !v.remove("A"));
    }

    // --- Observer ต้องไม่มี side effect ---
    private static void testObservers() {
        System.out.println("\n-- Observers --");

        BoundedStack v = new BoundedStack(Arrays.asList("A", "B", "C", "D", "E"),50);
        check("size reports 5", v.size() == 5);
        check("contains finds an existing video", v.contains("A"));
        check("contains rejects a missing video", !v.contains("Z"));
        check("Videos returns the full list in order", v.Videos().equals(Arrays.asList("A", "B", "C", "D", "E")));

        // เรียกซ้ำหลายครั้งต้องได้ผลเหมือนเดิม และไม่มี side effect
        int before = v.size();
        v.size();
        v.contains("A");
        v.Videos();
        check("observers have no side effects", v.size() == before);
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
        BoundedStack v = new BoundedStack(new ArrayList<String>(),50);
        v.add("A");
        List<String> got = v.Videos();
        got.clear();
        check("clearing result of Videos() does not affect BoundedStack", v.size() == 1);

        got = v.Videos();
        got.add("injected");
        check("adding to result of Videos() does not affect BoundedStack", v.size() == 1 && !v.contains("injected"));

        // สองครั้งต้องเป็นคนละ object
        check("Videos() returns a fresh list each call", v.Videos() != v.Videos());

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
