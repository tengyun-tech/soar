export interface ThemeToken {
  name: string;
  value: string;
}

export interface UiPreset {
  id: string;
  title: string;
  tokens: ThemeToken[];
}

export type UiTokenOverrides = Partial<Record<UiTokenName, string>>;

export type UiTokenName =
  | "color-brand-primary"
  | "color-brand-secondary"
  | "color-surface-page"
  | "color-surface-card"
  | "color-text-primary"
  | "color-text-muted"
  | "color-border-subtle"
  | "color-state-success"
  | "color-state-warning"
  | "color-state-danger";

const defaultTokens: ThemeToken[] = [
  {name: "color-brand-primary", value: "#0f766e"},
  {name: "color-brand-secondary", value: "#115e59"},
  {name: "color-surface-page", value: "#f4f7f5"},
  {name: "color-surface-card", value: "#ffffff"},
  {name: "color-text-primary", value: "#16302b"},
  {name: "color-text-muted", value: "#52706a"},
  {name: "color-border-subtle", value: "#cfe0da"},
  {name: "color-state-success", value: "#15803d"},
  {name: "color-state-warning", value: "#b45309"},
  {name: "color-state-danger", value: "#b91c1c"},
];

const slateTokens: ThemeToken[] = [
  {name: "color-brand-primary", value: "#1d4ed8"},
  {name: "color-brand-secondary", value: "#1e3a8a"},
  {name: "color-surface-page", value: "#f8fafc"},
  {name: "color-surface-card", value: "#ffffff"},
  {name: "color-text-primary", value: "#172554"},
  {name: "color-text-muted", value: "#475569"},
  {name: "color-border-subtle", value: "#cbd5e1"},
  {name: "color-state-success", value: "#15803d"},
  {name: "color-state-warning", value: "#c2410c"},
  {name: "color-state-danger", value: "#dc2626"},
];

export const defaultUiPreset: UiPreset = {
  id: "default",
  title: "Teal Default",
  tokens: defaultTokens,
};

export const slateUiPreset: UiPreset = {
  id: "slate",
  title: "Slate Workspace",
  tokens: slateTokens,
};

export const builtInUiPresets: UiPreset[] = [defaultUiPreset, slateUiPreset];

export function createUiCssVarName(tokenName: string): string {
  return `--soar-${tokenName}`;
}

export function createUiCssVars(preset: UiPreset): Record<string, string> {
  return Object.fromEntries(
    preset.tokens.map((token) => [createUiCssVarName(token.name), token.value]),
  );
}

export function resolveUiPreset(
  preset: UiPreset = defaultUiPreset,
  overrides: UiTokenOverrides = {},
): UiPreset {
  const tokens = preset.tokens.map((token) => ({
    ...token,
    value: overrides[token.name as UiTokenName] ?? token.value,
  }));
  return {
    ...preset,
    tokens,
  };
}
