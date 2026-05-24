package myproject.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.request.RequestSingleParam;
import myproject.common.sysLog.SysLog;
import myproject.common.utils.Result;
import myproject.convert.LostItemConvert;
import myproject.entity.LostItemEntity;
import myproject.query.LostItemQuery;
import myproject.service.LostItemService;
import myproject.vo.LostItemVO;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("lostitem")
@Tag(name = "失物求助")
@AllArgsConstructor
public class LostItemController {
    private final LostItemService lostItemService;

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "失物求助分页")
    public Result<PageResult<LostItemVO>> page(@RequestBody @Valid LostItemQuery query) {
        return Result.ok(lostItemService.page(query));
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "失物求助列表")
    public Result<List<LostItemVO>> list(@RequestBody @Valid LostItemQuery query) {
        return Result.ok(lostItemService.queryList(query));
    }

    @PostMapping("/info")
    @Operation(summary = "详情")
    @SysLog(title = "失物求助详情")
    public Result<LostItemVO> get(@RequestSingleParam(value = "id") Long id) {
        LostItemEntity entity = lostItemService.getById(id);
        return Result.ok(LostItemConvert.INSTANCE.convert(entity));
    }

    @PostMapping("save")
    @Operation(summary = "新增")
    @SysLog(title = "新增失物求助")
    public Result<String> save(@RequestBody LostItemVO vo) {
        lostItemService.save(vo);
        return Result.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改失物求助")
    public Result<String> update(@RequestBody @Valid LostItemVO vo) {
        lostItemService.update(vo);
        return Result.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除失物求助")
    public Result<String> delete(@RequestBody List<Long> idList) {
        lostItemService.delete(idList);
        return Result.ok();
    }

    @PostMapping("export")
    @Operation(summary = "导出")
    @SysLog(title = "导出失物求助")
    public void export(@RequestBody @Valid LostItemQuery query) {
        lostItemService.export(query);
    }

    @PostMapping("import")
    @Operation(summary = "导入")
    public Result<String> importLostItem(@RequestSingleParam(value = "file") String file) {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }
        file = file.replace("api/", "");
        lostItemService.importLostItem(new File(file));
        return Result.ok();
    }

    @SaIgnore
    @RequestMapping("/value/{xColumnName}/{yColumnName}")
    public Result value(@PathVariable("yColumnName") String yColumnName, @PathVariable("xColumnName") String xColumnName, HttpServletRequest request) {
        Map<String, Object> params = new HashMap<>();
        params.put("xColumn", xColumnName);
        params.put("yColumn", yColumnName);
        LambdaQueryWrapper<LostItemEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = lostItemService.selectValue(params, wrapper);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Map<String, Object> m : result) {
            for (String k : m.keySet()) {
                if (m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date) m.get(k)));
                }
            }
        }
        return Result.ok(result);
    }

    @SaIgnore
    @RequestMapping("/value/{xColumnName}/{yColumnName}/{timeStatType}")
    public Result valueDay(@PathVariable("yColumnName") String yColumnName, @PathVariable("xColumnName") String xColumnName, @PathVariable("timeStatType") String timeStatType, HttpServletRequest request) {
        Map<String, Object> params = new HashMap<>();
        params.put("xColumn", xColumnName);
        params.put("yColumn", yColumnName);
        params.put("timeStatType", timeStatType);
        LambdaQueryWrapper<LostItemEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = lostItemService.selectTimeStatValue(params, wrapper);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Map<String, Object> m : result) {
            for (String k : m.keySet()) {
                if (m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date) m.get(k)));
                }
            }
        }
        return Result.ok(result);
    }

    @SaIgnore
    @RequestMapping("/group/{columnName}")
    public Result group(@PathVariable("columnName") String columnName, HttpServletRequest request) {
        Map<String, Object> params = new HashMap<>();
        params.put("column", columnName);
        LambdaQueryWrapper<LostItemEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = lostItemService.selectGroup(params, wrapper);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Map<String, Object> m : result) {
            for (String k : m.keySet()) {
                if (m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date) m.get(k)));
                }
            }
        }
        return Result.ok(result);
    }
}
