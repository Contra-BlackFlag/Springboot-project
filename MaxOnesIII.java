import java.util.*;

public class MaxOnesIII {
    public static void main(String[] args) {
        int []arr = {0,0,1,1,0,0,1,1,1,0,1,1,0,0,0,1,1,1,1};
        Optimal(arr,2);
    }
    //111100110

    static void Optimal(int []arr, int k){
        int l = 0;
        int r = 0;
        int zero = 0;
        int max = 0;
       

    while (r < arr.length) {
    if (arr[r] == 0) {
        zero++;
    }

    while (zero > k) {
        if (arr[l] == 0) {
            zero--;
        }
        l++;
    }

    max = Math.max(max, r - l + 1);
    r++;
    }
        System.out.println(max);
}
    static void Brutealpha(int[] nums, int k){
        int max = 0;
        for (int i = 0; i < nums.length; i++) {
            int maxZero = 0;
            for (int j = i; j < nums.length; j++) {
                if (nums[j] == 0) {
                    maxZero++;
                }
                if (maxZero<=k) {
                    max = Integer.max(max, j - i + 1);
                }
                else{
                    break;
                }

            }
        }
        System.out.println(max);
    }


    static void Brute(int []nums,int k){
        List<List<Integer>> result = new ArrayList<>();
        for (int i = 0; i < nums.length; i++) {

            for (int j = i + 1; j < nums.length; j++) {
                List<Integer> temp = new ArrayList<>();
                for (int j2 = i; j2 <= j; j2++) {
                    temp.add(nums[j2]);
                }
                result.add(temp);
            }
        }
        System.out.println(result);
        int max = 0;
        for (int i = 0; i < result.size(); i++) {
            int temp = 0;
            for (int j = 0; j < result.get(i).size(); j++) {
                temp += result.get(i).get(j);
            }
            if (result.get(i).size() - temp <= k) {
                max = Integer.max(max, result.get(i).size());
            }
        }
        System.out.println(max);
    }
}
