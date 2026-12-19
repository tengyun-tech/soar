export default {
    extends: ["stylelint-config-standard"],
    overrides: [
        {
            files: ["**/*.vue", "**/*.html"],
            customSyntax: "postcss-html",
        },
    ],
    rules: {
        "rule-empty-line-before": [
            "always-multi-line",
            {
                except: ["first-nested"],
                ignore: ["after-comment"],
            },
        ],
    },
};
