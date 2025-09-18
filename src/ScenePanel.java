
    import javax.swing.*;
import java.awt.*;
import java.util.Random;

    public class ScenePanel extends JPanel {
        public static final int BALLS_AMOUNT = 3;
        private Player player;
        private Ball[] balls;
        private boolean start;

        // إضافات بسيطة: نقاط + زمن لزيادة الصعوبة
        private int score = 0;
        private long startTimeMs;
        private final Random levelRnd = new Random();

        public ScenePanel (int x, int y, int width, int height) {
            this.setBounds(x, y, width, height);
            this.setLayout(null);
            this.player = new Player(this);
            this.balls = new Ball[BALLS_AMOUNT];
            Random random = new Random();
            for (int i = 0; i < this.balls.length; i++) {
                this.balls[i] = new Ball(random.nextInt(width - Ball.SIZE), 0);
            }
            this.start = true;
            this.startTimeMs = System.currentTimeMillis();
            this.mainGameLoop();
        }

        public void startGame() {
            this.start = false;                // أو أي منطق يخص إيقاف/تشغيل الكرات
            this.requestFocusInWindow();      // عشان يلتقط لوحة المفاتيح
        }
        private void mainGameLoop () {
            new Thread(() -> {
                try { Thread.sleep(100); } catch (InterruptedException e) { }
                this.setFocusable(true);
                this.requestFocus();
                this.addKeyListener(new MovementListener(this));

                while (true) {
                    // زيادة الصعوبة كل 10 ثوانٍ: نضاعف عدد خطوات السقوط لكل إطار
                    long elapsedSec = (System.currentTimeMillis() - startTimeMs) / 1000;
                    int level = (int)(elapsedSec / 10);                 // 0,1,2,...
                    int speedMultiplier = Math.min(1 + level, 6);       // سقف بسيط للسرعة

                    for (Ball ball : this.balls) {
                        if (!this.start) {
                            for (int s = 0; s < speedMultiplier; s++) { // سقوط أسرع مع الوقت
                                ball.fall();
                            }
                        }
                        if (this.checkCollision(ball)) {
                            // التقاط
                            this.score++;
                            Toolkit.getDefaultToolkit().beep();         //קול
                            ball.setX(levelRnd.nextInt(getWidth() - Ball.SIZE));
                            ball.setY(0);
                        }
                        // إن خرجت الكرة أسفل اللوحة بدون التقاط، ارجعها للأعلى (حفاظًا على 3 كرات دائمًا)
                        if (ball.getY() > getHeight()) {
                            ball.setX(levelRnd.nextInt(getWidth() - Ball.SIZE));
                            ball.setY(0);
                        }
                    }

                    this.repaint();
                    try { Thread.sleep(20); } catch (InterruptedException e) { }
                }
            }).start();
        }

        @Override
        public void paintComponent (Graphics graphics) {
            super.paintComponent(graphics);
            this.player.paint(graphics); // نرسم اللاعب دائمًا

            for (Ball ball : this.balls) {
                ball.paint(graphics);
            }

            // عرض النقاط
            graphics.setColor(Color.BLACK);
            graphics.setFont(new Font("Arial", Font.BOLD, 18));
            graphics.drawString("Score: " + score, 10, 22);
        }

        public Player getPlayer () {
            return this.player;
        }

        private boolean checkCollision (Ball ball) {
            Rectangle ballRect = new Rectangle(ball.getX(), ball.getY(), Ball.SIZE, Ball.SIZE);
            Rectangle playerRect = new Rectangle(this.player.getX(), this.player.getY(), Player.SIZE, Player.SIZE);
            return ballRect.intersects(playerRect);
        }

    }

