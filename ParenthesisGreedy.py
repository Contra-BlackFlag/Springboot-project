def recursionP(strS, strI, count):
    if count<0 :
        return False
    if strI>=len(strS):
        return count == 0
    
    if strS[strI] == "(":
        return recursionP(strS,strI + 1,count+1)
    if strS[strI] == ")":
        return recursionP(strS,strI + 1,count-1)
    return recursionP(strS,strI + 1,count+1) or recursionP(strS,strI + 1, count - 1) or recursionP(strS,strI+1,count)


if __name__ == "__main__":
    strS = "(*))"
    count = 0
    index = 0
    print(recursionP(strS,index,count))    
