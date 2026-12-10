
// 项目列直接解析记录，兼容首次加载、刷新、搜索和 WebSocket 更新。
export function projectLabels(row) {
    const apply = row.processApply || row.processApplyEntity || row;
    const labels = value => (Array.isArray(value) ? value : typeof value === 'string' ? value.split('、') : [])
        .filter(value => value != null && String(value).trim() !== '')
        .map(value => String(value).trim());
    const project = labels(apply.projectName);
    if (project.length) return project;
    const keywords = labels(row.keyWords || apply.keyWord);
    if (keywords.length) return keywords;
    let detail = apply.detail;
    if (typeof detail === 'string') {
        try { detail = JSON.parse(detail); } catch (e) { detail = []; }
    }
    const findProjects = entries => {
        if (!Array.isArray(entries)) return [];
        for (const field of entries) {
            if (Array.isArray(field)) {
                const nested = findProjects(field);
                if (nested.length) return nested;
            } else if (field && (field.id === 'projectName' || ['项目', '平台', '所属项目', '项目名称', '平台/项目'].includes(field.name))) {
                const values = labels(field.value);
                if (values.length) return values;
            }
        }
        return [];
    };
    const fromDetail = findProjects(detail);
    return fromDetail.length ? fromDetail : labels(row.project_Cycle);
}

//针对列表项目展示公共处理
export function resultAnalysis(data, item) {
    if (['项目', '平台', '所属项目', '项目名称', '平台/项目'].includes(data.name)) {
        if (data.name == '所属项目') {
            item.project_Cycle = Array.isArray(data.value) ? data.value : [data.value];
            //item.projectName = item.project_Cycle.length > 0 ?  item.project_Cycle[0].toString() : ''
        } else {
            item.project_Cycle = data.value ? (data.value.split ? data.value.split('、') : data.value) : [];
        }
        // 列表项目列使用 keyWords；未配置关键词的流程从表单项目名称补齐。
        if (!Array.isArray(item.keyWords) || !item.keyWords.some(value => value && String(value).trim())) {
            const projects = Array.isArray(item.project_Cycle) ? item.project_Cycle : [item.project_Cycle];
            item.keyWords = projects.filter(value => value != null && String(value).trim() !== '')
                .map(value => String(value).trim());
        }
    }
    if (['上线环境', '发布环境'].includes(data.name)) {
        item.contition = data.value;
    }
    if (['发布类型'].includes(data.name)) {
        item.releaseType = data.value
    }
    return item
}
