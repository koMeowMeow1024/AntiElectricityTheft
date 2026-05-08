package com.ruoyi.web.controller.antitheft;

import com.ruoyi.antitheft.domain.MeterSamplePoint;
import com.ruoyi.antitheft.service.MeterSamplePointService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 电表96点采样数据Controller
 */
@RestController
@RequestMapping("/antitheft/meterSamplePoint")
public class MeterSamplePointController extends BaseController {

    @Autowired
    private MeterSamplePointService meterSamplePointService;

    /**
     * 查询列表（分页）
     */
    @GetMapping("/list")
    public TableDataInfo list(MeterSamplePoint meterSamplePoint) {
        startPage();
        List<MeterSamplePoint> list = meterSamplePointService.selectMeterSamplePointList(meterSamplePoint);
        return getDataTable(list);
    }

    /**
     * 导出Excel
     */
    @Log(title = "电表采样数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MeterSamplePoint meterSamplePoint) {
        List<MeterSamplePoint> list = meterSamplePointService.selectMeterSamplePointList(meterSamplePoint);
        ExcelUtil<MeterSamplePoint> util = new ExcelUtil<>(MeterSamplePoint.class);
        util.exportExcel(response, list, "电表采样数据");
    }

    /**
     * 获取详细信息
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(meterSamplePointService.selectMeterSamplePointById(id));
    }

    /**
     * 新增
     */
    @Log(title = "电表采样数据", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MeterSamplePoint meterSamplePoint) {

        // 参数校验
        if (meterSamplePoint.getMeterId() == null
                || meterSamplePoint.getSampleDate() == null
                || meterSamplePoint.getPointIndex() == null) {
            return error("关键参数不能为空");
        }

        // ✅ boolean唯一性校验（核心修改点）
        if (!meterSamplePointService.checkMeterSamplePointUnique(meterSamplePoint)) {
            return error("该时间点数据已存在！");
        }

        return toAjax(meterSamplePointService.insertMeterSamplePoint(meterSamplePoint));
    }

    /**
     * 修改
     */
    @Log(title = "电表采样数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MeterSamplePoint meterSamplePoint) {

        if (meterSamplePoint.getId() == null) {
            return error("ID不能为空");
        }

        // 参数校验
        if (meterSamplePoint.getMeterId() == null
                || meterSamplePoint.getSampleDate() == null
                || meterSamplePoint.getPointIndex() == null) {
            return error("关键参数不能为空");
        }

        // ✅ boolean唯一性校验
        if (!meterSamplePointService.checkMeterSamplePointUnique(meterSamplePoint)) {
            return error("该时间点数据已存在！");
        }

        return toAjax(meterSamplePointService.updateMeterSamplePoint(meterSamplePoint));
    }

    /**
     * 删除
     */
    @Log(title = "电表采样数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(meterSamplePointService.deleteMeterSamplePointByIds(ids));
    }
}