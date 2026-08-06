import java.util.*;
public class LongestSubsequencewithoutDuplicates {
    public static void main(String[] args) {
        Optimal("abcabcbb");

    }

    static void Optimal(String s){
        int l = 0;
        int r = 0;
        int max = 0;
        Map<Character,Integer> map = new HashMap<>();
        while(r<s.length() && l<s.length()) {
            if (!map.containsKey(s.charAt(r))) {
                map.put(s.charAt(r), r);
                max = Integer.max(max, r - l + 1);
                r++;

            }
            else if (map.containsKey(s.charAt(r)) && map.get(s.charAt(r)) >= l ) {
                
                l = map.get(s.charAt(r)) + 1;
                map.replace(s.charAt(r), r);
                max = Integer.max(max, r - l + 1);
                r++;
            }
            else{
                map.replace(s.charAt(r), r);
                max = Integer.max(max, r - l + 1);
                r++;

            }
        }
        System.out.println(max);
    }
    



    static void Brute(String s){
        List<String>Subset = new ArrayList<>();
        for (int i = 0; i < s.length(); i++) {
            String temp = "";
            for (int j = i; j < s.length(); j++) {
                if (j<s.length() - 1 && s.charAt(i) == s.charAt(j + 1)) {
                   break; 
                }
                temp += s.charAt(j);
                Subset.add(temp);
            }
            
        }
        List<String> Answer = new ArrayList<>();
        int max = 0;
        for (int i = 0; i < Subset.size(); i++) {
            boolean yes = false;
            Map<Character,Integer> map = new HashMap<>();
            for (int j = 0; j < Subset.get(i).length(); j++) {
                if (map.isEmpty() || !map.containsKey(Subset.get(i).charAt(j))) {
                    map.put(Subset.get(i).charAt(j), 1);
                }
                else{
                    yes  = true;
                    break;
                }
            }
            if (!yes) {
                Answer.add(Subset.get(i));
                max = Integer.max(max,Answer.get(Answer.size() -1).length());

            }

        }
        System.out.println(Answer);
        
        System.out.println(max);
    
    }
    

    
}

