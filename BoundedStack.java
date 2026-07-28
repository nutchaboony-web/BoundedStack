import java.util.*;
/**
 * BoundedStack คือ
 */
public class BoundedStack {
    
    private final List<String> MovieName;
    private final int MAX_MOVIENAME = 50 ;
    
    //AF (MovieName,MAX_MOVIENAME) = เป็นการเก็บรายชื่อหนัง
    //rI
    //-
    //-

    /**
     * 
     * @param MAX_MOVIENAME
     */
    public BoundedStack(int MAX_MOVIENAME){
        this.MovieName = new ArrayList<>();

    }

    /**
     * 
     * 
     */
    private void checkRep() {
        assert MovieName != null : "MovieName is not null";
        assert MovieName.size() <= MAX_MOVIENAME ;
        Set<String> seen = new HashSet<>();
        for(String s : MovieName){
            assert s != null ;
            assert s != "";
            assert seen.add(s) ;
        }
    }

    public BoundedStack(){
        this.MovieName = new ArrayList<>();
        checkRep();
    }

}