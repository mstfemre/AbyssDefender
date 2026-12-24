package proje;

import java.awt.event.KeyEvent;

/** Dugmeler arasinda yon tuslariyla (ve oyun koluyla) gezip secim yapmayi saglar. */
public class ButtonCursor {

    PixelButton[][] rows;
    PixelButton current;
    long lockedUntil;

    public ButtonCursor(PixelButton[][] rows) {
        this.rows = rows;
    }

    // Ilk gorunur dugmeyi secer. Ates tusu basiliyken yanlislikla secim olmasin diye kisa sure bekler.
    public void open(int lockMillis) {
        select(null);
        lockedUntil = System.currentTimeMillis() + lockMillis;
        move(0, 1);
    }

    public void close() {
        select(null);
    }

    void select(PixelButton button) {
        if (current != null) {
            current.setCursorOn(false);
        }
        current = button;
        if (current != null) {
            current.setCursorOn(true);
        }
    }

    // Tus bir gezinme ya da secim tusuysa isler ve true doner.
    public boolean key(int keyCode) {
        if (keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_A) {
            step(-1, 0);
        } else if (keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_D) {
            step(1, 0);
        } else if (keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_W) {
            step(0, -1);
        } else if (keyCode == KeyEvent.VK_DOWN || keyCode == KeyEvent.VK_S) {
            step(0, 1);
        } else if (keyCode == KeyEvent.VK_SPACE || keyCode == KeyEvent.VK_ENTER) {
            if (current == null || !current.isVisible()) {
                step(0, 1);
            } else if (System.currentTimeMillis() >= lockedUntil) {
                current.press();
            }
        } else {
            return false;
        }
        return true;
    }

    void step(int moveX, int moveY) {
        PixelButton before = current;
        move(moveX, moveY);
        if (current != before) {
            Sound.play("move");
        }
    }

    void move(int moveX, int moveY) {
        if (current == null || !current.isVisible()) {
            for (PixelButton[] row : rows) {
                for (PixelButton button : row) {
                    if (button.isVisible()) {
                        select(button);
                        return;
                    }
                }
            }
            return;
        }
        int row = 0;
        int column = 0;
        for (int i = 0; i < rows.length; i++) {
            for (int j = 0; j < rows[i].length; j++) {
                if (rows[i][j] == current) {
                    row = i;
                    column = j;
                }
            }
        }
        if (moveX != 0) {
            for (int j = column + moveX; j >= 0 && j < rows[row].length; j += moveX) {
                if (rows[row][j].isVisible()) {
                    select(rows[row][j]);
                    return;
                }
            }
            return;
        }
        for (int i = row + moveY; i >= 0 && i < rows.length; i += moveY) {
            PixelButton nearest = null;
            for (PixelButton button : rows[i]) {
                if (button.isVisible() && (nearest == null || distance(button) < distance(nearest))) {
                    nearest = button;
                }
            }
            if (nearest != null) {
                select(nearest);
                return;
            }
        }
    }

    int distance(PixelButton button) {
        return Math.abs(button.getX() + button.getWidth() / 2 - current.getX() - current.getWidth() / 2);
    }
}
