// The Frost Golem reads cognitive complexity with eslint-plugin-sonarjs (rule sonarjs/cognitive-complexity), and
// nothing else. `npm run gate` is the gate: a function above 5 (at 6 or more) fails it. golem.ts reads every
// function's score with GOLEM_RULES=size (above 0).
import sonarjs from 'eslint-plugin-sonarjs';
import tseslint from 'typescript-eslint';

const threshold = process.env.GOLEM_RULES === 'size' ? 0 : 5;

export default [
  {
    files: ['src/**/*.ts'],
    languageOptions: { parser: tseslint.parser },
    plugins: { sonarjs },
    rules: {
      'sonarjs/cognitive-complexity': ['error', threshold],
    },
  },
];
