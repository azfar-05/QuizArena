package quiz;

import javax.swing.*;

public class TimerThread extends Thread {

    private int timeLeft;
    private boolean running = true;

    private final JLabel timerLabel;
    private final Runnable onTimeout;

    public TimerThread(int seconds, JLabel timerLabel, Runnable onTimeout) {
        this.timeLeft = seconds;
        this.timerLabel = timerLabel;
        this.onTimeout = onTimeout;
    }

    // Stops the timer thread safely
    public void stopTimer() {
        running = false;
    }

    // Adds extra time (used for bonuses, if any)
    public synchronized void addSeconds(int s) {
        timeLeft += s;
    }

    // Reduces time but never lets it go below 1
    public synchronized void reduceSeconds(int s) {
        timeLeft = Math.max(1, timeLeft - s);
    }

    @Override
    public void run() {
        while (running && timeLeft >= 0) {

            int currentTime;
            synchronized (this) {
                currentTime = timeLeft;
            }

            // Update UI safely on EDT
            SwingUtilities.invokeLater(
                    () -> timerLabel.setText("Time: " + currentTime)
            );

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                return;
            }

            synchronized (this) {
                timeLeft--;
            }
        }

        // Trigger timeout action when time runs out
        if (running && timeLeft < 0) {
            SwingUtilities.invokeLater(onTimeout);
        }
    }
}
