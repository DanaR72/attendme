const Reports = (() => {
    const { el } = API;

    async function exportCsv(sectionId, label, msgId) {
        try {
            await API.download("/api/reports/sections/" + sectionId + "/export", label.replace(/\W+/g, "_") + "_attendance.csv");
        } catch (err) {
            API.showMessage(msgId, err.message);
        }
    }

    function card(r, msgId) {
        const exportBtn = el("button", { class: "btn secondary small", type: "button", id: "export-" + r.sectionId }, "⬇ تصدير CSV");
        exportBtn.addEventListener("click", () => exportCsv(r.sectionId, r.courseCode + "_S" + r.sectionNo, msgId));

        const level = r.attendanceRate >= 85 ? "" : (r.attendanceRate >= 75 ? "warn" : "danger");
        const risk = r.studentsAtRisk.length === 0
            ? el("p", { class: "muted mt" }, "لا يوجد طلاب قريبون من حد الغياب.")
            : el("div", { class: "table-wrap mt" },
                el("table", {},
                    el("thead", {}, el("tr", {}, el("th", {}, "طالب معرض للحرمان"), el("th", {}, "الرقم الجامعي"),
                        el("th", {}, "حاضر"), el("th", {}, "متأخر"), el("th", {}, "غائب"), el("th", {}, "نسبة الغياب"))),
                    el("tbody", {}, r.studentsAtRisk.map(s => el("tr", { class: "highlight" },
                        el("td", {}, el("strong", {}, s.fullName)), el("td", {}, s.universityId),
                        el("td", {}, s.present), el("td", {}, s.late), el("td", {}, s.absent),
                        el("td", {}, el("span", { class: "badge absent" }, s.absencePct + "%")))))));

        return el("div", { class: "card" },
            el("div", { style: "display:flex;justify-content:space-between;gap:12px;flex-wrap:wrap" },
                el("div", {},
                    el("div", { class: "course-code" }, r.courseCode + " · شعبة " + r.sectionNo + " · " + r.term),
                    el("h2", {}, r.courseTitle),
                    el("p", { class: "sub" }, r.instructorName + " · " + r.enrolledStudents + " طالب · " +
                        r.closedSessions + " جلسة · حد الغياب " + r.absenceLimitPct + "%")),
                el("div", {}, exportBtn)),
            el("div", { class: "counts" },
                el("div", { class: "count-pill neutral" }, el("span", { class: "n" }, r.attendanceRate + "%"), el("span", { class: "t" }, "الحضور")),
                el("div", { class: "count-pill present" }, el("span", { class: "n" }, r.present), el("span", { class: "t" }, "حاضر")),
                el("div", { class: "count-pill late" }, el("span", { class: "n" }, r.late), el("span", { class: "t" }, "متأخر")),
                el("div", { class: "count-pill absent" }, el("span", { class: "n" }, r.absent), el("span", { class: "t" }, "غائب")),
            el("div", { class: "progress-label" }, el("span", {}, "معدل الحضور"), el("span", {}, r.attendanceRate + "%")),
            el("div", { class: "progress " + level }, el("span", { style: "width:" + r.attendanceRate + "%" })),
            risk);
    }

    async function renderSectionCards(containerId, msgId, term) {
        try {
            const q = term ? "?term=" + encodeURIComponent(term) : "";
            const reports = await API.request("/api/reports/sections" + q);
            const box = document.getElementById(containerId);
            box.replaceChildren();
            if (reports.length === 0) {
                box.appendChild(el("div", { class: "card empty" }, el("h3", {}, "لا توجد شعب لعرض تقاريرها.")));
            }
            reports.forEach(r => box.appendChild(card(r, msgId)));
            return reports;
        } catch (err) {
            API.showMessage(msgId, err.message);
            return [];
        }
    }

    return { renderSectionCards, exportCsv };
})();
