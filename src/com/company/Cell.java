package com.company;

public class Cell {
    private boolean isOpen = false;
    private boolean isBomb = false;
    private boolean isFlag = false;
    private int number = 0;

    public void open() {
        isOpen = true;
    }

    public boolean isEmpty() {
        return number == 0;
    }

    public boolean isOpen() {
        return isOpen;
    }

    public void toggleFlag() {
        if(!isOpen) {
            isFlag = !isFlag;
        }
    }

    public void putFlag() {
        isFlag = true;
    }

    public boolean isFlag() {
        return isFlag;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public void placeBomb() {
        isBomb = true;
    }

    public boolean isBomb() {
        return isBomb;
    }

    public int getNumber() {
        return number;
    }

    public String getFileName() {
        if(isOpen) {
            if(isBomb) {
                return "booom.png";
            }
            return number + ".png";
        }
        if (isFlag) {
            return "flag.png";
        }
        return "closed.png";
    }
}
