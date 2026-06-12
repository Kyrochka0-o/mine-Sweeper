package com.company;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.Year;

public class Controller {
    private static final int WIDTH = 9;
    private static final int HEIGHT = 9;
    private static final int SQUARE_SIZE = 48;
    private static final int FRAME_WIDTH = WIDTH * SQUARE_SIZE;
    private static final int FRAME_HEIGHT = HEIGHT * SQUARE_SIZE;
    private static final int BOMBS_AMOUNT = 20;

    private View view;
    private Graphics graphics;
    private Cell[][] cells = new Cell[WIDTH][HEIGHT];
    private boolean isGameOver = false;
    boolean isFirst = true;

    public void setView(View view) {
        this.view = view;
    }


    private void render() {
        BufferedImage image = new BufferedImage(FRAME_WIDTH, FRAME_HEIGHT, BufferedImage.TYPE_INT_RGB);
        graphics = image.getGraphics();
        drawField();
        view.setImage(image);
    }

    private void fillCells() {
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                cells[x][y] = new Cell();
            }
        }
    }

    private BufferedImage loadImage(String fileName) {
        try {
            return ImageIO.read(new File("img/" + fileName));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void placeBomb() {
        Cell cell;
        do {
            cell = cells[random(WIDTH)][random(HEIGHT)];
        } while (cell.isBomb());
        cell.placeBomb();
    }

    private void placeBombs() {
        for (int i = 0; i < BOMBS_AMOUNT; i++) {
            placeBomb();
        }
    }

    private int random(int limit) {
        return (int) (Math.random() * limit);
    }

    public void handleMouseClick(int mouseX, int mouseY, boolean isLmb) {
        int x = mouseX / SQUARE_SIZE;
        int y = mouseY / SQUARE_SIZE;
        if (isGameOver) {
            return;
        }
        if (isLmb) {
            if (cells[x][y].isFlag()) {
                return;
            }
            if (isFirst) {
                ifFilled(x, y);
                isFirst = false;
            }
            if (!cells[x][y].isEmpty()) {
                openAround(x, y);
            }
            open(x, y);
            if (cells[x][y].isBomb()) {
                openBombs();
                isGameOver = true;
            }
            if (isWin()) {
                isGameOver = true;
                placeFlags();
            }
        } else {
            cells[x][y].toggleFlag();
        }
        //checkIsEmpty(x, y);
        render();
    }

    public void start() {
        view.create(FRAME_WIDTH, FRAME_HEIGHT);
        fillCells();
        placeBombs();
        checkNumbers();
        render();
    }

    private void openAround(int centerX, int centerY) {
        if (cells[centerX][centerY].getNumber() == checkFlagsAround(centerX, centerY)) {
            for (int x = centerX - 1; x <= centerX + 1; x++) {
                for (int y = centerY - 1; y <= centerY + 1; y++) {
                    if (isPositionValid(x, y) && !cells[x][y].isFlag()) {
                        open(x, y);
                        if (cells[x][y].isBomb()) {
                            isGameOver = true;

                            openBombs();
                        }
                    }
                }
            }
        }
    }

    private void fillAgain() {
        fillCells();
        placeBombs();
        checkNumbers();
    }

    private void ifFilled(int x, int y) {
        while (!cells[x][y].isEmpty()) {
            fillAgain();
        }
    }

    private void openBombs() {
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                if (cells[x][y].isBomb()) {
                    cells[x][y].open();
                }
            }
        }
    }

    private void placeFlags() {
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                if (cells[x][y].isBomb()) {
                    cells[x][y].putFlag();
                }
            }
        }
    }

    private boolean isWin() {
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                if (!cells[x][y].isOpen() && !cells[x][y].isBomb()) {
                    return false;
                }
            }
        }
        return true;
    }


    private boolean isPositionValid(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private int checkAround(int centerX, int centerY) {
        int bombsNum = 0;
        for (int x = centerX - 1; x <= centerX + 1; x++) {
            for (int y = centerY - 1; y <= centerY + 1; y++) {
                if (isPositionValid(x, y) && cells[x][y].isBomb()) {
                    bombsNum++;
                }
            }
        }
        return bombsNum;
    }

    private int checkFlagsAround(int centerX, int centerY) {
        int flagsCount = 0;
        for (int x = centerX - 1; x <= centerX + 1; x++) {
            for (int y = centerY - 1; y <= centerY + 1; y++) {
                if (isPositionValid(x, y) && cells[x][y].isFlag()) {
                    flagsCount++;
                }
            }
        }
        return flagsCount;
    }

    private void checkNumbers() {
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                cells[x][y].setNumber(checkAround(x, y));
            }
        }
    }

    private void checkIsEmpty(int centerX, int centerY) {
        if (!cells[centerX][centerY].isEmpty() && cells[centerX][centerY].isOpen()) {
            return;
        }
        if (cells[centerX][centerY].isEmpty()) {
            for (int x = centerX - 1; x <= centerX + 1; x++) {
                for (int y = centerY - 1; y <= centerY + 1; y++) {
                    if (x == centerX && y == centerY) {
                        continue;
                    }
                    if (isPositionValid(x, y)) {
                        cells[x][y].open();
                        checkIsEmpty(x, y);
                    }
                }
            }
        }
    }

    private void open(int x, int y) {
        if (cells[x][y].isOpen()) {
            return;
        }
        cells[x][y].open();
        if (cells[x][y].isEmpty()) {
            for (int cX = x - 1; cX <= x + 1; cX++) {
                for (int cY = y - 1; cY <= y + 1; cY++) {
                    if (isPositionValid(cX, cY)) {
                        open(cX, cY);
                    }
                }
            }
        }
    }

    private void drawField() {
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                draw(loadImage(cells[x][y].getFileName()), x, y);
            }
        }
    }

    private void draw(BufferedImage image, int x, int y) {
        graphics.drawImage(image, x * SQUARE_SIZE, y * SQUARE_SIZE, null);
    }
}
