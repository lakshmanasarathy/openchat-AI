const API_URL = "http://localhost:8080/users/register";

document
    .getElementById("registerForm")
    .addEventListener("submit", async function (event) {

        event.preventDefault();

        const fullName = document.getElementById("fullName").value.trim();
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const confirmPassword = document.getElementById("confirmPassword").value;

        const message = document.getElementById("message");

        // Check password
        if (password !== confirmPassword) {
            message.textContent = "Passwords do not match.";
            return;
        }

        try {

            const response = await fetch(API_URL, {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    fullName: fullName,
                    email: email,
                    password: password
                })

            });

            const result = await response.text();

            if (!response.ok) {

                message.textContent = result || "Registration failed.";
                return;

            }

            // Store email temporarily
            sessionStorage.setItem("otpEmail", email);

            message.textContent = "Registration successful! Redirecting to OTP verification...";

            // Navigate to OTP page
            setTimeout(() => {

                window.location.href = "otp.html";

            }, 1000);

        } catch (error) {

            console.error(error);

            message.textContent = "Unable to connect to server.";

        }

    });