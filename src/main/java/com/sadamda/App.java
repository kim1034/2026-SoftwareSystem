package com.sadamda;

import com.sadamda.controller.AppContext;
import com.sadamda.view.MainFrame;

import javax.swing.SwingUtilities;

/** 사담다 애플리케이션 진입점. */
public class App {
    public static void main(String[] args) {
        // 화면에 그릴 때와 글자 폭을 잴 때 같은 안티앨리어싱을 써서, 굵은 글씨가 "…"로 잘리지 않게 한다
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        AppContext context = new AppContext();
        SwingUtilities.invokeLater(() -> new MainFrame(context).setVisible(true));
    }
}
