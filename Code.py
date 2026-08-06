from collections import defaultdict

def moveZeroes():
    SizeOfArray = int(input())
    arr = list(map(int,input().split(',')))
    ans = []
    noOfZeroes = 0
    for num in arr:
        if num == 0:
            noOfZeroes += 1
        else :
            ans.append(num)
    for i in range(noOfZeroes):
        ans.append(0)
    print(*ans)

def ToggleBits():
    NoInput = int(input())
    binaryRepr = bin(NoInput)[2:]
    print(binaryRepr)
    ansBit = ""
    for bit in binaryRepr :
        if bit == "0":
            ansBit+= "1"
        elif bit == "1":
            ansBit += "0"
    print(ansBit)
    ans = int(ansBit,2)
    print(ans)

def Sunday():
    map = {"Monday" : 6,"Tuesday":5, "Wednesday" : 4, "Thursday" : 3 , "Friday" : 2, "Saturday" : 1, "Sunday" : 0}
    startday = input()
    noOfdays = int(input())    #13
    sunday = 0
    if map[startday] < noOfdays:
        sunday+=1 
        noOfdays -= map[startday]
    while noOfdays >= 7 :
        sunday+=1
        noOfdays -= 7
    print(sunday) 

def Sort012():
    
        
    print(map)


if __name__ == "__main__":
    Sort012()