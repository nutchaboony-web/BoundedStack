import java.util.*;

/**
 * ทำโดย 
 * นางสาว ณัชชา บุญญกามะ 6821651141
 * นาย เสฎฐวุฒิ ลิภา 6821651868
 * 
 * 
 * BoundedStack คือ ที่เก็บรายการวิดีโอ โดยข้อมูลใน Videos คือรายการวิดีโอที่จัดเก็บอยู่ตามลำดับเดียวกับใน List และสามารถเก็บได้สูงสุด capacity รายการ
 *
 * checkRep()
 * เช็ค Videos ไม่เป็น null, capacity ไม่น้อยกว่า 0, จำนวนวิดีโอไม่เกิน capacity, สมาชิกทุกตัวไม่เป็น null, สมาชิกทุกตัวไม่เป็นสตริงว่าง, ไม่มีข้อมูลซ้ำกันใน videos
 * 
 * Constructor มี 2 ตัว
 * 1. ถ้า capacity น้อยกว่า 0 จะเกิด IllegalArgumentException, กำหนดค่า capacity, สร้าง Videos เป็น ArrayList ว่าง, เรียก checkRep() เพื่อตรวจสอบ RI
 * 2. เช็ค initial ไม่เป็น null, capacity ไม่น้อยกว่า 0, initial ขนาดไม่เกิน capacity, เช็คว่าไม่มี null, ไม่มีสตริงว่าง ("") และไม่มีข้อมูลซ้ำม คัดลอกข้อมูลจาก initial ไปเก็บใน Videos (Defensive Copy), เรียก checkRep()
 * 
 * add()
 * เพิ่มวิดีโอเข้าใน BoundedStack, ถ้า video เป็น null หรือสตริงว่าง จะเกิด IllegalArgumentException, ถ้าวิดีโอมีอยู่แล้ว จะไม่เพิ่ม, ถ้าจำนวนวิดีโอเท่ากับ capacity จะไม่เพิ่ม, ถ้าผ่านทุกเงื่อนไข จะเพิ่มลงใน videos
 * 
 * remove()
 * ลบวิดีโอออกจาก BoundedStack, ตรวจสอบว่ามีวิดีโออยู่ใน videos หรือไม่ หากไม่มี จะคืนค่า false หากมี จะลบออกและคืนค่า true
 *
 * size()
 * คืนค่าจำนวนวิดีโอที่เก็บอยู่ในปัจจุบัน 
 * 
 * contains()
 * ตรวจสอบว่ามีวิดีโออยู่ใน BoundedStack หรือไม่
 * 
 * Videos()
 * คืนรายการวิดีโอทั้งหมด, สร้าง ArrayList ใหม่จาก Videos, คืนค่า list ใหม่เพื่อป้องกันการแก้ไขข้อมูลภายในคลาส (Defensive Copy / Rep Exposure Protection)
 * 
 * sorted()
 * สร้าง BoundedStack ใหม่ที่มีวิดีโอเรียงลำดับแล้ว, คัดลอกข้อมูลจาก Videos, เรียงลำดับด้วย sort, สร้าง BoundedStack ใหม่จากข้อมูลที่เรียงแล้ว, ไม่แก้ไขออบเจ็กต์เดิม (เป็น Producer Method)
    
 */
public class BoundedStack {
    
    private final List<String> Videos;
    private final int capacity;
    
    // Abstraction Function :
    // AF (Videos,capacity) = เป็นการเก็บรายการวิดีโอ


    // Representation Invariant:
    // 1. Videos != null
    // 2. capacity >= 0
    // 3. Videos.size() <= capacity
    // 4. ทุก element ใน Videos ไม่เป็น null
    // 5. ทุก element ใน Videos ไม่เป็นสตริงว่าง ("")
    // 6. ไม่มี element ซ้ำกันใน Videos
    
    // Safety from rep exposure :
    // ตัวแปร Videos ถูกประกาศเป็น private final
    // ใน Contructor คัดลอกข้อมูลจาก input list เข้ามาใหม่ (Defensive Copy)
    // ใน Observer Videos() คัดลอก List ใหม่ส่งกลับไป เพื่อป้องกัน client แก้ข้อมูลภายในตรงๆ


    /**
     * เขียน checkRep()
     * แปลง RI ทุกข้อเป็น assert
     */
    private void checkRep() {
        assert Videos != null : "Videos is not null";
        assert capacity >= 0;
        assert Videos.size() <= capacity ;
        Set<String> seen = new HashSet<>();
        for(String v : Videos){
            assert v != null ;
            assert !v.isEmpty();
            assert seen.add(v) ;
            
        }
    }
    
    // ===== Creator =====
    
    /**
     * [สร้าง BoundedStack ว่าง]
     * @param capacity ต้องไม่น้อยกว่า 0
     * @throws IllegalArgumentException ถ้า capacity น้อยกว่า 0
     */
    public BoundedStack(int capacity){
        if (capacity < 0) throw new IllegalArgumentException("Capacity cann't be negative");
        this.capacity = capacity;
        this.Videos = new ArrayList<>();
        checkRep();
    }
    /**
     * [สร้าง BoundedStack จากรายการวิดีโอที่ให้มา]
     * ห้ามเก็บ reference ของ initial ตรง ๆ
     * @param initial ต้องไม่เป็น null และต้องมีขนาดน้อยกว่า capacity , capacity ต้องมากกว่า 0
     * @throws IllegalArgumentException ถ้า initial และ capacity ผิดเงื่อนไข
     */
    public BoundedStack(List<String> initial, int capacity) {
        if(initial == null) throw new IllegalArgumentException();
        if (capacity < 0) throw new IllegalArgumentException("Capacity cannot be negative");
        this.capacity = capacity;
        if(initial.size()>capacity) throw new IllegalArgumentException();
        Set<String> seen = new HashSet<>();
        for (String v : initial){
            if(v==null) throw new IllegalArgumentException();
            if(v.isEmpty()) throw new IllegalArgumentException();
            if(!seen.add(v)) throw new IllegalArgumentException();
        }

        this.Videos = new ArrayList<>(initial);  
        checkRep();
    }
    
    // ===== Mutators =====
    
    /**
     * [เพิ่มวิดีโอต่อท้าย BoundedStack]
     * @param video ชื่อต้องไม่เป็น null หรือ ข้อความว่าง
     * @throw IllegalArgumentException ถ้า video เป็น null หรือ ข้อความว่าง
     * @return true ถ้าเพิ่ม video ได้ , false เมื่อมี video ซ้ำหรือพื้นที่เต็ม
     */
    public boolean add(String video) {

        if(video == null || video.isEmpty()) throw new IllegalArgumentException();  
        if(Videos.contains(video)) return false;
        if(Videos.size()==capacity) return false;
        Videos.add(video) ;
        return true;   
    }
    /**
     * [ลบวิดีโอออกจาก BoundedStack]
     * @param video ชื่อที่ต้องการลบ
     * @return true ถ้าลบออกได้ , false ถ้าไม่เจอวิดีโอนี้
     */
    public boolean remove(String video) {
        if(!Videos.contains(video)) return false;
        Videos.remove(video);
        return true;
    }
    
    // ===== Observers =====

    /**
     * คืนจำนวนวิดีโอใน Videos
     */
    public int size() { 
        return Videos.size();  
    }
    /**
     * ตรวจดูว่ามีวิดีโอซ้ำอยู่มั้ย
     */
    public boolean contains(String video) {
        return Videos.contains(video);   
    }
    /**
     * [คืนรายการวิดีโอทั้งหมดตามลำดับ]
     * ห้ามคืน reference ของ Videos ตรงๆ 
     */
    public List<String> Videos() {
        return new ArrayList<>(Videos);  
    }
    
    // ===== Producer =====
    
    /**
     * [คืน BoundedStack ใหม่ที่มีวิดีโอเดียวกันแต่เรียงลำดับแล้ว]
     * ต้องไม่ยุ่งกับ BoundedStack เดิมเด็ดขาด
     * @return BoundedStack เดิมที่เรียงลำดับแล้ว
     */
    public BoundedStack sorted() {
        List<String> copy = new ArrayList<>(Videos);
        Collections.sort(copy);
        return new BoundedStack(copy, this.capacity);
    }
    

}