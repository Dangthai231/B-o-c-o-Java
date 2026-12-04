package com.eventmanager.fe.gui.Admin;

import com.eventmanager.fe.gui.Admin.common.*;
import com.eventmanager.fe.gui.Canbo.Lapbaocaothongke;

import java.awt.*;

/**
 * MÀN HÌNH "BÁO CÁO": dùng lại màn hình báo cáo thống kê của Cán bộ.
 */
public class BaoCaoPanel extends TrangAdmin {

    private final Lapbaocaothongke baoCao = new Lapbaocaothongke();

    public BaoCaoPanel(DieuHuong dieuHuong) {
        super(dieuHuong);
        vungNoiDung.add(baoCao.getMainPanel(), BorderLayout.CENTER);
    }

    @Override
    public void taiLai() {
        baoCao.taiLai();
    }
}
