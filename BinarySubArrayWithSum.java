public class BinarySubArrayWithSum {
    public static void main(String[] args) {
        int[] arr ={1,0,1,0,1,1,1,1};
        Optimal(arr, 1);
    }
    //
    static void Optimal(int arr[], int k){
        int l = 0;
        int sum = 0;
        int noA = 0;
        int r= 0;
        while(l< arr.length && r<arr.length) {
            
            if (sum == k) {
                noA++;
            }
            if (sum>k) {
                sum = sum -  arr[l];
                l++;
            }
                sum += arr[r];
                r++;
            
        }
        System.out.println(sum);
        while (l < arr.length) {
            
            if (sum == k) {
                noA++;
            }
            sum -= arr[l];
            l++;
        }
        System.out.println(l);
        System.out.println(noA);
    }
}
