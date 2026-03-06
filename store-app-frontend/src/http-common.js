import axios from "axios";

const baseURL = process.env.REACT_APP_API_BASE_URL || "https://localhost:8080";

export default axios.create({
    baseURL,
    headers: {
        "Content-type": "application/json",
        "Access-Control-Allow-Origin": "*"
    }
});
