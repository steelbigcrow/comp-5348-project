import axios from "axios/dist/browser/axios.cjs";

export default axios.create({
    baseURL: "https://localhost:8080",
    headers: {
        "Content-type": "application/json",
        "Access-Control-Allow-Origin": "*"
    }
});
