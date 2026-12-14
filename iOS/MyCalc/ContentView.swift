// xcode: set sdk=iOS

import SwiftUI
import UIKit

struct CalculatorTheme: Codable, Equatable {
    var backgroundTop = "#151515"
    var backgroundBottom = "#050505"
    var numberButton = "#2B2B2B"
    var numberText = "#FFFFFF"
    var specialButton = "#6B6B6B"
    var specialText = "#FFFFFF"
    var operatorButton = "#FF9500"
    var operatorText = "#FFFFFF"
    var displayNumber = "#FFFFFF"
    var settingsButton = "#333333"

    static let defaults = CalculatorTheme()
    func color(_ hex: String) -> Color { Color(hex: hex) }
    func value(for key: ThemeColorKey) -> String {
        switch key {
        case .backgroundTop: return backgroundTop
        case .backgroundBottom: return backgroundBottom
        case .numberButton: return numberButton
        case .numberText: return numberText
        case .specialButton: return specialButton
        case .specialText: return specialText
        case .operatorButton: return operatorButton
        case .operatorText: return operatorText
        case .displayNumber: return displayNumber
        case .settingsButton: return settingsButton
        }
    }
    mutating func set(_ hex: String, for key: ThemeColorKey) {
        switch key {
        case .backgroundTop: return backgroundTop = hex
        case .backgroundBottom: return backgroundBottom = hex
        case .numberButton: return numberButton = hex
        case .numberText: return numberText = hex
        case .specialButton: return specialButton = hex
        case .specialText: return specialText = hex
        case .operatorButton: return operatorButton = hex
        case .operatorText: return operatorText = hex
        case .displayNumber: return displayNumber = hex
        case .settingsButton: return settingsButton = hex
        }
    }
}

enum ThemeColorKey: String, CaseIterable, Identifiable {
    case backgroundTop, backgroundBottom, numberButton, numberText
    case specialButton, specialText, operatorButton, operatorText, displayNumber, settingsButton
    var id: String { rawValue }
    var title: String {
        switch self {
        case .backgroundTop: return "Background Top"
        case .backgroundBottom: return "Background Bottom"
        case .numberButton: return "Number Buttons"
        case .numberText: return "Number Text"
        case .specialButton: return "Special Buttons"
        case .specialText: return "Special Text"
        case .operatorButton: return "Operator Buttons"
        case .operatorText: return "Operator Text"
        case .displayNumber: return "Display Number"
        case .settingsButton: return "Settings Button"
        }
    }
}

extension Color {
    init(hex: String) {
        let chars = Array(hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted))
        var value: UInt64 = 0
        Scanner(string: String(chars)).scanHexInt64(&value)
        let r = Double((value >> 16) & 0xFF) / 255
        let g = Double((value >> 8) & 0xFF) / 255
        let b = Double(value & 0xFF) / 255
        self.init(.sRGB, red: r, green: g, blue: b, opacity: 1)
    }
    var hexString: String {
        let ui = UIColor(self)
        var r: CGFloat = 0, g: CGFloat = 0, b: CGFloat = 0, a: CGFloat = 0
        ui.getRed(&r, green: &g, blue: &b, alpha: &a)
        return String(format: "#%02X%02X%02X", Int(r * 255), Int(g * 255), Int(b * 255))
    }
}

struct CalculationEntry: Codable, Identifiable, Equatable {
    var id = UUID()
    var expression: String
    var result: String
    var date = Date()
}

struct ContentView: View {
    @AppStorage("mycalc_theme_json") private var themeJSON = ""
    @AppStorage("mycalc_history_json") private var historyJSON = ""
    @State private var theme = CalculatorTheme.defaults
    @State private var display = "0"
    @State private var parts: [String] = []
    @State private var expression = ""
    @State private var resetDisplay = false
    @State private var justCalculated = false
    @State private var history: [CalculationEntry] = []
    @State private var showCustomizer = false
    @State private var showHistory = false

    private let columns = Array(repeating: GridItem(.flexible(), spacing: 10), count: 4)
    private let ops = ["+", "−", "×", "÷"]

    var body: some View {
        ZStack {
            LinearGradient(colors: [theme.color(theme.backgroundTop), theme.color(theme.backgroundBottom)],
                           startPoint: .topLeading, endPoint: .bottomTrailing)
                .ignoresSafeArea()
            VStack(spacing: 14) {
                HStack {
                    topIcon("clock.arrow.circlepath") { showHistory = true }
                    Spacer()
                    Text("MY CALC")
                        .font(.system(size: 13, weight: .heavy, design: .rounded))
                        .tracking(3)
                        .foregroundStyle(theme.color(theme.displayNumber).opacity(0.55))
                    Spacer()
                    topIcon("slider.horizontal.3") { showCustomizer = true }
                }
                Spacer(minLength: 2)
                VStack(alignment: .trailing, spacing: 12) {
                    Text(expression.isEmpty ? " " : expression)
                        .font(.system(size: 18, weight: .medium, design: .rounded))
                        .foregroundStyle(theme.color(theme.displayNumber).opacity(0.55))
                        .lineLimit(2)
                        .multilineTextAlignment(.trailing)
                        .frame(maxWidth: .infinity, alignment: .trailing)
                    Text(display)
                        .font(.system(size: display.count <= 8 ? 62 : display.count <= 11 ? 51 : display.count <= 15 ? 41 : display.count <= 19 ? 33 : 27,
                                      weight: .light, design: .rounded))
                        .minimumScaleFactor(0.35)
                        .lineLimit(1)
                        .contentTransition(.numericText())
                        .foregroundStyle(theme.color(theme.displayNumber))
                        .frame(maxWidth: .infinity, alignment: .trailing)
                }
                .padding(20)
                .frame(maxWidth: .infinity, minHeight: 142, alignment: .bottomTrailing)
                .background(.white.opacity(0.045), in: RoundedRectangle(cornerRadius: 26))
                .overlay(RoundedRectangle(cornerRadius: 26).stroke(.white.opacity(0.06)))
                LazyVGrid(columns: columns, spacing: 10) {
                    key("AC", kind: .special) { clearAll() }
                    key("+/−", kind: .special) { toggleSign() }
                    key("%", kind: .special) { percent() }
                    key("÷", kind: .operatorKey) { choose("÷") }
                    key("7") { digit("7") }; key("8") { digit("8") }; key("9") { digit("9") }
                    key("×", kind: .operatorKey) { choose("×") }
                    key("4") { digit("4") }; key("5") { digit("5") }; key("6") { digit("6") }
                    key("−", kind: .operatorKey) { choose("−") }
                    key("1") { digit("1") }; key("2") { digit("2") }; key("3") { digit("3") }
                    key("+", kind: .operatorKey) { choose("+") }
                    key("⌫", kind: .special) { backspace() }; key("0") { digit("0") }
                    key(".") { decimal() }; key("=", kind: .operatorKey) { calculate() }
                }
            }
            .padding(.horizontal, 18)
            .padding(.top, 8)
            .padding(.bottom, 10)
        }
        .preferredColorScheme(.dark)
        .onAppear(perform: load)
        .onChange(of: theme) { _, _ in saveTheme() }
        .onChange(of: history) { _, _ in saveHistory() }
        .sheet(isPresented: $showCustomizer) {
            ThemeCustomizer(theme: $theme)
                .presentationDetents([.large]).presentationDragIndicator(.visible)
        }
        .sheet(isPresented: $showHistory) {
            HistoryView(history: $history) { item in restore(item) }
                .presentationDetents([.large]).presentationDragIndicator(.visible)
        }
    }

    private func topIcon(_ symbol: String, action: @escaping () -> Void) -> some View {
        Button { action(); haptic() } label: {
            Image(systemName: symbol).font(.system(size: 19, weight: .semibold))
                .foregroundStyle(theme.color(theme.numberText))
                .frame(width: 46, height: 46)
                .background(theme.color(theme.settingsButton), in: RoundedRectangle(cornerRadius: 16))
        }
    }

    private enum KeyKind { case number, special, operatorKey }
    private func key(_ title: String, kind: KeyKind = .number, action: @escaping () -> Void) -> some View {
        let bg: String
        let fg: String
        switch kind {
        case .number: bg = theme.numberButton; fg = theme.numberText
        case .special: bg = theme.specialButton; fg = theme.specialText
        case .operatorKey: bg = theme.operatorButton; fg = theme.operatorText
        }
        return Button {
            action()
            haptic()
        } label: {
            GeometryReader { geometry in
                Text(title)
                    .font(.system(
                        size: title.count > 2 ? 21 : 28,
                        weight: .medium,
                        design: .rounded
                    ))
                    .foregroundStyle(theme.color(fg))
                    .frame(maxWidth: .infinity)
                    .frame(
                        height: min(
                            76,
                            max(55, (geometry.size.height - 10) / 1.0)
                        )
                    )
                    .background(
                        theme.color(bg),
                        in: RoundedRectangle(
                            cornerRadius: 22,
                            style: .continuous
                        )
                    )
                    .overlay(
                        RoundedRectangle(cornerRadius: 22)
                            .stroke(.white.opacity(0.035))
                    )
            }
            .frame(height: 76)
        }
        .buttonStyle(PressScaleStyle())
    }

    private func digit(_ d: String) {
        if resetDisplay || justCalculated {
            display = d; resetDisplay = false; justCalculated = false
            if parts.isEmpty { expression = "" }
        } else if display == "0" || display == "Error" { display = d }
        else if display.count < 16 { display += d }
    }
    private func decimal() {
        if resetDisplay || justCalculated {
            display = "0."; resetDisplay = false; justCalculated = false
            if parts.isEmpty { expression = "" }
        } else if !display.contains(".") && display != "Error" { display += "." }
    }
    
    private func choose(_ op: String) {
        guard display != "Error" else {
            clearAll()
            return
        }

        // Continue the previous result when an operator is pressed after "=".
        if justCalculated {
            parts = [display, op]
            justCalculated = false
            expression = parts.joined(separator: " ")
            resetDisplay = true
            return
        }

        // Replace an operator if another operator is pressed consecutively.
        if resetDisplay, let last = parts.last, ops.contains(last) {
            parts[parts.count - 1] = op
        } else {
            parts.append(display)
            parts.append(op)
        }

        expression = parts.joined(separator: " ")
        resetDisplay = true
    }

    private func calculate() {
        guard display != "Error", !parts.isEmpty else { return }
        if resetDisplay, let last = parts.last, ops.contains(last) { return }
        let tokens = parts + [display]
        let full = tokens.joined(separator: " ")
        guard let answer = evaluate(tokens) else {
            expression = full + " ="; display = "Error"; parts = []
            resetDisplay = true; justCalculated = true; return
        }
        display = format(answer); expression = full + " ="
        history.insert(CalculationEntry(expression: full, result: display), at: 0)
        if history.count > 100 { history = Array(history.prefix(100)) }
        parts = []; resetDisplay = true; justCalculated = true
    }
    private func evaluate(_ tokens: [String]) -> Double? {
        guard !tokens.isEmpty, tokens.count % 2 == 1 else { return nil }
        var nums: [Double] = [], operators: [String] = []
        for (i, token) in tokens.enumerated() {
            if i.isMultiple(of: 2) {
                guard let n = Double(token), n.isFinite else { return nil }; nums.append(n)
            } else {
                guard ops.contains(token) else { return nil }; operators.append(token)
            }
        }
        var reduced: [Double] = [nums[0]], reducedOps: [String] = []
        for (i, op) in operators.enumerated() {
            let next = nums[i + 1]
            if op == "×" || op == "÷" {
                guard let prev = reduced.popLast() else { return nil }
                if op == "÷" && next == 0 { return nil }
                let n = op == "×" ? prev * next : prev / next
                guard n.isFinite else { return nil }; reduced.append(n)
            } else {
                reducedOps.append(op); reduced.append(next)
            }
        }
        var result = reduced[0]
        for (i, op) in reducedOps.enumerated() { result = op == "+" ? result + reduced[i + 1] : result - reduced[i + 1] }
        return result.isFinite ? result : nil
    }
    private func toggleSign() {
        guard let n = Double(display), display != "Error" else { return }; display = format(-n)
    }
    private func percent() {
        guard let n = Double(display), display != "Error" else { return }; display = format(n / 100)
    }
    private func backspace() {
        guard !resetDisplay && !justCalculated else { return }
        if display.count <= 1 || (display.count == 2 && display.hasPrefix("-")) { display = "0" }
        else { display.removeLast() }
    }
    private func clearAll() {
        display = "0"; parts = []; expression = ""; resetDisplay = false; justCalculated = false
    }
    private func format(_ n: Double) -> String {
        guard n.isFinite else { return "Error" }
        if abs(n) < 1e-10 { return "0" }
        if abs(n) < 1e15 && n.rounded() == n { return String(format: "%.0f", n) }
        var s = String(format: "%.10f", n)
        while s.contains(".") && s.last == "0" { s.removeLast() }
        if s.last == "." { s.removeLast() }
        return s == "-0" ? "0" : s
    }
    private func load() {
        if let data = themeJSON.data(using: .utf8), let value = try? JSONDecoder().decode(CalculatorTheme.self, from: data) { theme = value }
        else { saveTheme() }
        if let data = historyJSON.data(using: .utf8), let value = try? JSONDecoder().decode([CalculationEntry].self, from: data) { history = value }
    }
    private func saveTheme() {
        guard let data = try? JSONEncoder().encode(theme), let s = String(data: data, encoding: .utf8) else { return }
        themeJSON = s
    }
    private func saveHistory() {
        guard let data = try? JSONEncoder().encode(history), let s = String(data: data, encoding: .utf8) else { return }
        historyJSON = s
    }
    private func restore(_ item: CalculationEntry) {
        display = item.result; expression = item.expression + " ="; parts = []
        resetDisplay = true; justCalculated = true; showHistory = false
    }
    private func haptic() { UIImpactFeedbackGenerator(style: .light).impactOccurred() }
}

struct PressScaleStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label.scaleEffect(configuration.isPressed ? 0.94 : 1)
            .opacity(configuration.isPressed ? 0.88 : 1)
            .animation(.spring(response: 0.18, dampingFraction: 0.62), value: configuration.isPressed)
    }
}

struct HistoryView: View {
    @Binding var history: [CalculationEntry]
    var onSelect: (CalculationEntry) -> Void
    @Environment(\.dismiss) private var dismiss
    var body: some View {
        NavigationStack {
            ZStack {
                Color(red: 0.045, green: 0.045, blue: 0.05).ignoresSafeArea()
                if history.isEmpty {
                    VStack(spacing: 12) {
                        Image(systemName: "clock.arrow.circlepath").font(.system(size: 42)).foregroundStyle(.white.opacity(0.35))
                        Text("No calculations yet").font(.title3.weight(.semibold)).foregroundStyle(.white)
                        Text("Your recent calculations will appear here.").font(.subheadline).foregroundStyle(.white.opacity(0.5))
                    }
                } else {
                    List {
                        ForEach(history) { item in
                            Button { onSelect(item); dismiss() } label: {
                                VStack(alignment: .trailing, spacing: 6) {
                                    Text(item.expression).font(.subheadline).foregroundStyle(.white.opacity(0.55))
                                    Text(item.result).font(.title2.weight(.medium)).foregroundStyle(.white)
                                }.frame(maxWidth: .infinity, alignment: .trailing).padding(.vertical, 5)
                            }.listRowBackground(Color.white.opacity(0.055))
                        }
                        .onDelete { history.remove(atOffsets: $0) }
                    }.scrollContentBackground(.hidden)
                }
            }
            .navigationTitle("History").navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarLeading) { Button("Done") { dismiss() }.foregroundStyle(.orange) }
                ToolbarItem(placement: .topBarTrailing) { Button("Clear All", role: .destructive) { history.removeAll() }.disabled(history.isEmpty) }
            }
        }.preferredColorScheme(.dark)
    }
}

struct ThemeCustomizer: View {
    @Binding var theme: CalculatorTheme
    @Environment(\.dismiss) private var dismiss
    @State private var selected: ThemeColorKey = .operatorButton
    @State private var hue = 0.09
    @State private var saturation = 1.0
    @State private var brightness = 1.0

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 20) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text("Appearance").font(.largeTitle.bold()).foregroundStyle(.white)
                        Text("Make your calculator yours").foregroundStyle(.white.opacity(0.55))
                    }
                    preview
                    Text("Customize Colors").font(.headline).foregroundStyle(.white)
                    VStack(spacing: 8) {
                        ForEach(ThemeColorKey.allCases) { key in
                            Button {
                                selected = key
                                setPicker(theme.value(for: key))
                            } label: {
                                HStack(spacing: 12) {
                                    RoundedRectangle(cornerRadius: 8).fill(theme.color(theme.value(for: key)))
                                        .frame(width: 34, height: 34)
                                        .overlay(RoundedRectangle(cornerRadius: 8).stroke(.white.opacity(0.15)))
                                    Text(key.title).font(.subheadline.weight(.medium)).foregroundStyle(.white)
                                    Spacer()
                                    Text(theme.value(for: key)).font(.system(size: 11, weight: .semibold, design: .monospaced)).foregroundStyle(.white.opacity(0.55))
                                    if selected == key { Image(systemName: "checkmark.circle.fill").foregroundStyle(theme.color(theme.operatorButton)) }
                                }.padding(10)
                                    .background(.white.opacity(selected == key ? 0.09 : 0.035), in: RoundedRectangle(cornerRadius: 14))
                                    .overlay(RoundedRectangle(cornerRadius: 14).stroke(selected == key ? theme.color(theme.operatorButton) : .clear, lineWidth: 1.5))
                            }.buttonStyle(.plain)
                        }
                    }
                    VStack(alignment: .leading, spacing: 14) {
                        HStack {
                            Text(selected.title).font(.headline).foregroundStyle(.white)
                            Spacer()
                            Text(theme.value(for: selected)).font(.system(.caption, design: .monospaced).weight(.semibold)).foregroundStyle(.white.opacity(0.7))
                            RoundedRectangle(cornerRadius: 6).fill(theme.color(theme.value(for: selected))).frame(width: 28, height: 28)
                        }
                        SaturationBrightnessPicker(hue: $hue, saturation: $saturation, brightness: $brightness).frame(height: 190).clipShape(RoundedRectangle(cornerRadius: 13))
                        Text("Hue").font(.caption.weight(.semibold)).foregroundStyle(.white.opacity(0.65))
                        HueSlider(hue: $hue).frame(height: 26)
                    }.padding(16).background(.white.opacity(0.045), in: RoundedRectangle(cornerRadius: 20))
                        .overlay(RoundedRectangle(cornerRadius: 20).stroke(.white.opacity(0.07)))
                    Button {
                        theme = .defaults
                        setPicker(theme.value(for: selected))
                    } label: {
                        Label("Reset to Default Theme", systemImage: "arrow.counterclockwise")
                            .font(.subheadline.weight(.semibold)).foregroundStyle(.white)
                            .frame(maxWidth: .infinity).padding(.vertical, 15)
                            .background(.white.opacity(0.09), in: RoundedRectangle(cornerRadius: 16))
                    }
                }.padding(20)
            }
            .background(Color(red: 0.055, green: 0.055, blue: 0.06).ignoresSafeArea())
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .topBarTrailing) {
                Button("Done") { dismiss() }.fontWeight(.semibold).foregroundStyle(theme.color(theme.operatorButton))
            } }
        }
        .preferredColorScheme(.dark)
        .onAppear { setPicker(theme.value(for: selected)) }
        .onChange(of: hue) { _, _ in applyColor() }
        .onChange(of: saturation) { _, _ in applyColor() }
        .onChange(of: brightness) { _, _ in applyColor() }
    }

    private var preview: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Live Preview").font(.headline).foregroundStyle(.white)
            HStack(spacing: 9) {
                previewKey("7", bg: theme.numberButton, fg: theme.numberText)
                previewKey("8", bg: theme.numberButton, fg: theme.numberText)
                previewKey("AC", bg: theme.specialButton, fg: theme.specialText)
                previewKey("+", bg: theme.operatorButton, fg: theme.operatorText)
            }
            Text("123.45").font(.system(size: 36, weight: .light, design: .rounded))
                .foregroundStyle(theme.color(theme.displayNumber)).frame(maxWidth: .infinity, alignment: .trailing)
        }.padding(16)
            .background(LinearGradient(colors: [theme.color(theme.backgroundTop), theme.color(theme.backgroundBottom)], startPoint: .topLeading, endPoint: .bottomTrailing), in: RoundedRectangle(cornerRadius: 22))
            .overlay(RoundedRectangle(cornerRadius: 22).stroke(.white.opacity(0.08)))
    }
    private func previewKey(_ title: String, bg: String, fg: String) -> some View {
        Text(title).font(.system(size: 16, weight: .semibold, design: .rounded)).foregroundStyle(theme.color(fg))
            .frame(maxWidth: .infinity).frame(height: 44).background(theme.color(bg), in: RoundedRectangle(cornerRadius: 13))
    }
    private func applyColor() {
        theme.set(Color(hue: hue, saturation: saturation, brightness: brightness).hexString, for: selected)
    }
    private func setPicker(_ hex: String) {
        var h: CGFloat = 0, s: CGFloat = 0, b: CGFloat = 0, a: CGFloat = 0
        UIColor(Color(hex: hex)).getHue(&h, saturation: &s, brightness: &b, alpha: &a)
        hue = Double(h); saturation = Double(s); brightness = Double(b)
    }
}

struct SaturationBrightnessPicker: View {
    @Binding var hue: Double
    @Binding var saturation: Double
    @Binding var brightness: Double
    var body: some View {
        GeometryReader { proxy in
            ZStack {
                Color(hue: hue, saturation: 1, brightness: 1)
                LinearGradient(colors: [.white, .clear], startPoint: .leading, endPoint: .trailing)
                LinearGradient(colors: [.clear, .black], startPoint: .top, endPoint: .bottom)
                Circle().fill(.black.opacity(0.15)).overlay(Circle().stroke(.white, lineWidth: 2))
                    .frame(width: 22, height: 22)
                    .position(x: saturation * proxy.size.width, y: (1 - brightness) * proxy.size.height)
                    .shadow(color: .black.opacity(0.35), radius: 3)
            }.contentShape(Rectangle())
                .gesture(DragGesture(minimumDistance: 0).onChanged { value in
                    saturation = min(1, max(0, value.location.x / max(proxy.size.width, 1)))
                    brightness = 1 - min(1, max(0, value.location.y / max(proxy.size.height, 1)))
                })
                .onChange(of: hue) { _, _ in }
        }
    }
}

struct HueSlider: View {
    @Binding var hue: Double
    var body: some View {
        GeometryReader { proxy in
            ZStack {
                LinearGradient(colors: (0...12).map { Color(hue: Double($0) / 12, saturation: 1, brightness: 1) },
                               startPoint: .leading, endPoint: .trailing).clipShape(Capsule())
                Circle().fill(Color(hue: hue, saturation: 1, brightness: 1))
                    .frame(width: 25, height: 25).overlay(Circle().stroke(.white, lineWidth: 2))
                    .shadow(color: .black.opacity(0.3), radius: 3)
                    .position(x: min(max(hue, 0), 1) * proxy.size.width, y: proxy.size.height / 2)
            }.contentShape(Rectangle())
                .gesture(DragGesture(minimumDistance: 0).onChanged { value in
                    hue = min(1, max(0, value.location.x / max(proxy.size.width, 1)))
                })
        }
    }
}
