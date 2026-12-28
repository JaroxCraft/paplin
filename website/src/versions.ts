import { readFileSync } from "node:fs";
import type { ExpressiveCodePlugin } from "@astrojs/starlight/expressive-code";

const read = (path: string) => readFileSync(new URL(`../../${path}`, import.meta.url), "utf8");

const properties = read("gradle.properties");
const catalog = read("gradle/libs.versions.toml");

function find(text: string, pattern: RegExp): string {
  const value = text.match(pattern)?.[1];
  if (!value) throw new Error(`No version found for ${pattern}`);
  return value;
}

/** The versions of the build, so the guides never name an old one. */
const versions: Record<string, string> = {
  PAPLIN: find(properties, /^paplinVersion=(.+?)\s*$/m),
  MINECRAFT: find(catalog, /^minecraft = "(.+)"/m),
  KOTLIN: find(catalog, /^kotlin = "(.+)"/m),
  COMMANDAPI: find(catalog, /^commandapi = "(.+)"/m),
  PAPERWEIGHT: find(catalog, /^paperweight-userdev = .*version = "(.+?)"/m),
};

/** Expressive Code plugin that replaces `%PAPLIN%` and the like in code blocks. */
export function fillVersions(): ExpressiveCodePlugin {
  return {
    name: "versions",
    hooks: {
      preprocessCode({ codeBlock }) {
        for (const line of codeBlock.getLines()) {
          for (const match of [...line.text.matchAll(/%([A-Z]+)%/g)].reverse()) {
            const version = versions[match[1]];
            if (!version) throw new Error(`Unknown version ${match[0]}`);
            line.editText(match.index, match.index + match[0].length, version);
          }
        }
      },
    },
  };
}
