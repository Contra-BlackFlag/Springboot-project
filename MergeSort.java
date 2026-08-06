import java.util.ArrayList;
import java.util.Arrays;

public class MergeSort{
    public static void main(String[] args) {
        int arr[] = {5,1,2,7,3,4,6};
        quickSort(arr, 0, 6);
        System.out.println(Arrays.toString(arr));
    }

    static void quickSort(int arr[], int low, int high){
        if (low >= high) {
            return;
        }
        int mid = (low + high)/2;
        int pivot = arr[mid];
        int i = low;
        int j = high;
        while (i<=j) {
            while (arr[i]<pivot) {
                i++;
            }
            while (arr[j]>pivot) {
                j--;
            }
            if (i<=j) {
                int temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
                i++;
                j--;
            }
        }
        quickSort(arr, low, j);
        quickSort(arr, i, high);
    }




    static void Merge(int[] arr, int low, int high){
        if (low>=high) {
            return;
        }
        int mid = (low + high)/2;
        Merge(arr, low, mid);
        Merge(arr, mid + 1, high);

        Sort(arr, low, mid, high);

    }

    static void Sort(int arr[], int low, int mid , int high){
        int i = low;
        int j = mid + 1;
        ArrayList<Integer> temp = new ArrayList<>();
        while (i<=mid && j<=high) {
            if (arr[i]<=arr[j]) {
                temp.add(arr[i]);
                i++;
            }
            else{
                temp.add(arr[j]);
                j++;
            }
        }
        while (i<=mid) {
            temp.add(arr[i]);
            i++;
        }
        while (j<=high) {
            temp.add(arr[j]);
            j++;
        }

        for (int index = low; index <= high; index++) {
            arr[index] = temp.get(index - low);
        }
    }

}