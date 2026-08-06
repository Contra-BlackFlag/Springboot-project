# AABABBA
from collections import defaultdict
def Optimal(s,k):
    r = 0
    l = 0
    arr = []
    for char in s:
        arr.append(char)

    map = defaultdict(int)
    max = 0
    maxL = 0
    while r<len(arr) and l<len(arr):
        map[arr[r]]+= 1
        if max < map[arr[r]]:
            max = map[arr[r]]
        change = r - l + 1  - max
        
        if change>k:
            map[arr[l]] -= 1
            l+=1
            max-=1
        else :
            if maxL < r - l + 1:
                maxL = r - l + 1
        r+=1
    print(maxL)



    

if __name__ == "__main__":
    Brute("AABABBABA",2)





