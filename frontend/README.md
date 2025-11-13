Frontend for DS2025 example project

This React app is intentionally contained inside the `frontend` folder. It provides:
- A login page where you enter username/password (demo/local) and then select a role (Admin or Client).
- Admin pages for CRUD operations on users and devices, and assigning devices to users.
- Client page for viewing devices assigned to the client account.

How to run
1. From `frontend` folder install dependencies:
   npm install
2. Start the dev server (it will open at http://localhost:3000 by default):
   npm start

API base URL
The frontend calls a backend REST API. By default it points at `http://localhost:8080`.
To change it, set the environment variable `REACT_APP_API_BASE_URL` before running.
On Windows PowerShell:

  $env:REACT_APP_API_BASE_URL = 'http://localhost:8080'; npm start

Notes
- Authentication: the frontend now integrates with the backend `/auth` endpoints. On login the app POSTs to `/auth/login` to obtain a token and then GETs `/auth/me` to fetch the user profile (roles, id, username, etc.). The token is stored in `localStorage` under `api_token` and sent as `Authorization: Bearer <token>` on subsequent requests.
- Registration: you can create a new user from the frontend at the `/register` page (fills `username`, `password`, `role` and POSTs to `/auth/register`). After successful registration the app redirects to the login page.
- The admin CRUD operations call the following endpoints (common REST patterns):
  - GET/POST/PUT/DELETE /users
  - GET/POST/PUT/DELETE /devices
  - POST /users/{userId}/devices  (assign device)
  - GET /users/{userId}/devices    (list devices for user)

If your backend uses different endpoints or requires a different authentication flow, adapt `src/api.js` accordingly.
# Getting Started with Create React App

This project was bootstrapped with [Create React App](https://github.com/facebook/create-react-app).

## Available Scripts

In the project directory, you can run:

### `npm start`

Runs the app in the development mode.\
Open [http://localhost:3000](http://localhost:3000) to view it in your browser.

The page will reload when you make changes.\
You may also see any lint errors in the console.

### `npm test`

Launches the test runner in the interactive watch mode.\
See the section about [running tests](https://facebook.github.io/create-react-app/docs/running-tests) for more information.

### `npm run build`

Builds the app for production to the `build` folder.\
It correctly bundles React in production mode and optimizes the build for the best performance.

The build is minified and the filenames include the hashes.\
Your app is ready to be deployed!

See the section about [deployment](https://facebook.github.io/create-react-app/docs/deployment) for more information.

### `npm run eject`

**Note: this is a one-way operation. Once you `eject`, you can't go back!**

If you aren't satisfied with the build tool and configuration choices, you can `eject` at any time. This command will remove the single build dependency from your project.

Instead, it will copy all the configuration files and the transitive dependencies (webpack, Babel, ESLint, etc) right into your project so you have full control over them. All of the commands except `eject` will still work, but they will point to the copied scripts so you can tweak them. At this point you're on your own.

You don't have to ever use `eject`. The curated feature set is suitable for small and middle deployments, and you shouldn't feel obligated to use this feature. However we understand that this tool wouldn't be useful if you couldn't customize it when you are ready for it.

## Learn More

You can learn more in the [Create React App documentation](https://facebook.github.io/create-react-app/docs/getting-started).

To learn React, check out the [React documentation](https://reactjs.org/).

### Code Splitting

This section has moved here: [https://facebook.github.io/create-react-app/docs/code-splitting](https://facebook.github.io/create-react-app/docs/code-splitting)

### Analyzing the Bundle Size

This section has moved here: [https://facebook.github.io/create-react-app/docs/analyzing-the-bundle-size](https://facebook.github.io/create-react-app/docs/analyzing-the-bundle-size)

### Making a Progressive Web App

This section has moved here: [https://facebook.github.io/create-react-app/docs/making-a-progressive-web-app](https://facebook.github.io/create-react-app/docs/making-a-progressive-web-app)

### Advanced Configuration

This section has moved here: [https://facebook.github.io/create-react-app/docs/advanced-configuration](https://facebook.github.io/create-react-app/docs/advanced-configuration)

### Deployment

This section has moved here: [https://facebook.github.io/create-react-app/docs/deployment](https://facebook.github.io/create-react-app/docs/deployment)

### `npm run build` fails to minify

This section has moved here: [https://facebook.github.io/create-react-app/docs/troubleshooting#npm-run-build-fails-to-minify](https://facebook.github.io/create-react-app/docs/troubleshooting#npm-run-build-fails-to-minify)
