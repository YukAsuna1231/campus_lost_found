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
import myproject.convert.FoundItemConvert;
import myproject.entity.FoundItemEntity;
import myproject.query.FoundItemQuery;
import myproject.service.FoundItemService;
import myproject.vo.FoundItemVO;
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
@RequestMapping({"found_item", "lostpropertyinformation"})
@Tag(name = "失物信息")
@AllArgsConstructor
public class FoundItemController {
    private final FoundItemService foundItemService;

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看失物信息分页")
    public Result<PageResult<FoundItemVO>> page(@RequestBody @Valid FoundItemQuery query) {
        PageResult<FoundItemVO> page = foundItemService.page(query);
        return Result.ok(page);
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "查看失物信息列表")
    public Result<List<FoundItemVO>> list(@RequestBody @Valid FoundItemQuery query) {
        List<FoundItemVO> list = foundItemService.queryList(query);
        return Result.ok(list);
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看失物信息")
    public Result<FoundItemVO> get(@RequestSingleParam(value = "id") Long id) {
        FoundItemEntity entity = foundItemService.getById(id);
        return Result.ok(FoundItemConvert.INSTANCE.convert(entity));
    }

    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存失物信息")
    public Result<String> save(@RequestBody FoundItemVO vo) {
        foundItemService.save(vo);
        return Result.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改失物信息")
    public Result<String> update(@RequestBody @Valid FoundItemVO vo) {
        foundItemService.update(vo);
        return Result.ok();
    }

    @PostMapping("top")
    @Operation(summary = "置顶切换")
    @SysLog(title = "切换失物置顶状态")
    public Result<String> top(@RequestBody FoundItemVO vo) {
        foundItemService.updateTopStatus(vo.getId(), vo.getIsTop());
        return Result.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除失物信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        foundItemService.delete(idList);
        return Result.ok();
    }

    @PostMapping("export")
    @Operation(summary = "导出")
    @SysLog(title = "导出失物信息列表")
    public void export(@RequestBody @Valid FoundItemQuery query) {
        foundItemService.export(query);
    }

    @PostMapping("import")
    @Operation(summary = "导入")
    public Result<String> importFoundItem(@RequestSingleParam(value = "file") String file) {
        if (file.isEmpty()) {
            return Result.error("请选择需要上传的文件");
        }
        file = file.replace("api/", "");
        File importFile = new File(file);
        foundItemService.importFoundItem(importFile);
        return Result.ok();
    }

    @SaIgnore
    @RequestMapping("/value/{xColumnName}/{yColumnName}")
    public Result value(@PathVariable("yColumnName") String yColumnName, @PathVariable("xColumnName") String xColumnName, HttpServletRequest request) {
        Map<String, Object> params = new HashMap<>();
        params.put("xColumn", xColumnName);
        params.put("yColumn", yColumnName);
        LambdaQueryWrapper<FoundItemEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = foundItemService.selectValue(params, wrapper);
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
        LambdaQueryWrapper<FoundItemEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = foundItemService.selectTimeStatValue(params, wrapper);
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
        LambdaQueryWrapper<FoundItemEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = foundItemService.selectGroup(params, wrapper);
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
