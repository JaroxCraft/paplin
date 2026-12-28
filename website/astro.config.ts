import { defineConfig } from "astro/config";
import starlight from "@astrojs/starlight";
import linksValidator from "starlight-links-validator";
import { fillVersions } from "./src/versions.ts";

const repo = "https://github.com/JaroxCraft/paplin";

export default defineConfig({
  site: "https://paplin.jarox.dev",
  devToolbar: { enabled: false },
  integrations: [
    starlight({
      title: "Paplin",
      logo: { src: "./public/favicon.svg", alt: "" },
      favicon: "/favicon.svg",
      social: [{ icon: "github", label: "GitHub", href: repo }],
      editLink: { baseUrl: `${repo}/edit/master/website/` },
      head: [
        {
          tag: "meta",
          attrs: { property: "og:image", content: "https://paplin.jarox.dev/social-preview.png" },
        },
      ],
      customCss: ["./src/styles/font.css", "./src/styles/tokens.css", "./src/styles/docs.css"],
      expressiveCode: {
        themes: ["github-dark-default", "github-light-default"],
        plugins: [fillVersions()],
        defaultProps: { overridesByLang: { sh: { frame: "none" } } },
        styleOverrides: {
          borderRadius: "12px",
          borderColor: "var(--line)",
          codeBackground: "var(--sunken)",
          codeFontFamily: "var(--mono)",
          codeFontSize: "14px",
          frames: {
            frameBoxShadowCssValue: "none",
            editorBackground: "var(--sunken)",
            editorTabBarBackground: "var(--sunken)",
            editorActiveTabBackground: "var(--sunken)",
            editorActiveTabIndicatorTopColor: "transparent",
            editorTabBarBorderBottomColor: "var(--line)",
          },
        },
      },
      plugins: [linksValidator({ exclude: ["/api/"] })],
      sidebar: [
        { label: "Start here", items: ["index", "getting-started", "migration"] },
        {
          label: "Basics",
          items: ["guides/commands", "guides/events", "guides/scheduler", "guides/chat"],
        },
        {
          label: "Game",
          items: ["guides/items", "guides/menus", "guides/scoreboard", "guides/persistent-data"],
        },
        { label: "Modules", items: ["guides/coroutines", "guides/config", "guides/purpur"] },
        {
          label: "Reference",
          items: [
            { label: "API reference", link: "/api/" },
            { label: "Releases", link: `${repo}/releases` },
            { label: "Contributing", link: `${repo}/blob/master/CONTRIBUTING.md` },
          ],
        },
      ],
    }),
  ],
});
