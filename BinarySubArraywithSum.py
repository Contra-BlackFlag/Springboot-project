def Optimal(arr,goal):
    if goal<0:
        return 0
    r = 0
    l = 0
    sum = 0
    no = 0
    while r < len(arr):
        sum += arr[r]
        while sum>goal:
            sum -= arr[l]
            l+= 1
        no = no + r - l + 1
        r+=1
     
    return no
# 1,0,1,0, 1
if __name__ == "__main__":

    arr = [1,0,1,0,1]
    a = Optimal(arr,2)
    b = Optimal(arr,1)

    print(a - b)
