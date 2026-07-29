import java.util.*;

/**
 * BoundedStack คือ
 */
public class BoundedStack {
    
    private final List<String> Videos;
    private final int capacity;
    
    //AF (Videos,capacity) = เป็นการเก็บรายชื่อหนัง
    //RI Video != null, capacity >= 0, Videos.size() <= capacity

    private void checkRep() {
        assert Videos != null : "Videos is not null";
        assert capacity >= 0;
        assert Videos.size() <= capacity ;
        Set<String> seen = new HashSet<>();
        for(String m : Videos){
            assert m != null ;
            assert !m.isEmpty();
            assert seen.add(m) ;
            
        }
    }
    /**
     * 
     * 
     */
    public BoundedStack(int capacity){
        if (capacity < 0) throw new IllegalArgumentException("Capacity cannot be negative");
        this.capacity = capacity;
        this.Videos = new ArrayList<>();
        checkRep();
    }
    /**
     * 
     * 
     */
    public BoundedStack(List<String> initial, int capacity) {
        if(initial == null) throw new IllegalArgumentException();
        if (capacity < 0) throw new IllegalArgumentException("Capacity cannot be negative");
        this.capacity = capacity;
        if(initial.size()>capacity) throw new IllegalArgumentException();
        Set<String> seen = new HashSet<>();
        for (String m : initial){
            if(m==null) throw new IllegalArgumentException();
            if(m.isEmpty()) throw new IllegalArgumentException();
            if(!seen.add(m)) throw new IllegalArgumentException();
        }

        this.Videos = new ArrayList<>(initial);  
        checkRep();
    }
    /**
     * 
     * 
     */
    public boolean add(String video) {

        if(video == null || video.isEmpty()) throw new IllegalArgumentException();     
        if(Videos.contains(video)) return false;
        if(Videos.size()==capacity) return false;
        Videos.add(video) ;
        return true;   
    }
    /**
     * 
     * 
     */
    public boolean remove(String video) {
        if(!Videos.contains(video)) return false;
        Videos.remove(video);
        return true;
    }
    /**
     * 
     * 
     */
    public int size() { 
        return Videos.size();  
    }
    /**
     * 
     * 
     */
    public boolean contains(String video) {
        return Videos.contains(video);   
    }
    /**
     * 
     * 
     */
    public BoundedStack sorted() {
        List<String> copy = new ArrayList<>(Videos);
        Collections.sort(copy);
        return new BoundedStack(copy, this.capacity);
    }
    /**
     * 
     * 
     */
    public List<String> Videos() {
        return new ArrayList<>(Videos);  
    }
    

}