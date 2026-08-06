Height = int(input())
climb = int(input())
slips = int(input())

netClimb = climb - slips

C = 0
hops = 0
while C<Height:
    if C + climb >= Height:
        C += climb
        hops+=1
        break
    else :
        C+=netClimb
        hops+=1
print(hops)