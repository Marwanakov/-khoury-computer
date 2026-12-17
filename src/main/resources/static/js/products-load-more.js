document.addEventListener("DOMContentLoaded", () => {
  const productBatch = document.querySelector(
    "[data-product-batch]",
  );

  const loadMoreContainer = document.querySelector(
    "[data-products-load-more-container]",
  );

  const loadMoreButton = document.querySelector(
    "[data-products-load-more]",
  );

  const errorMessage = document.querySelector(
    "[data-products-load-more-error]",
  );

  if (
    !productBatch ||
    !loadMoreContainer ||
    !loadMoreButton
  ) {
    return;
  }

  let loading = false;

  const readHasMore = (batch) =>
    batch.dataset.hasMore === "true";

  const loadMoreProducts = async () => {
    if (loading || !readHasMore(productBatch)) {
      return;
    }

    loading = true;
    loadMoreButton.disabled = true;
    loadMoreButton.textContent = "Loading...";

    if (errorMessage) {
      errorMessage.hidden = true;
    }

    try {
      const parameters = new URLSearchParams(
        window.location.search,
      );

      parameters.set(
        "offset",
        productBatch.dataset.nextOffset || "30",
      );

      const response = await fetch(
        `/products/load-more?${parameters.toString()}`,
        {
          method: "GET",
          headers: {
            "X-Requested-With": "XMLHttpRequest",
          },
        },
      );

      if (!response.ok) {
        throw new Error(
          `Product request failed with status ${response.status}`,
        );
      }

      const responseHtml = await response.text();

      const template = document.createElement("template");

      template.innerHTML = responseHtml.trim();

      const nextBatch = template.content.querySelector(
        "[data-product-batch]",
      );

      if (!nextBatch) {
        throw new Error(
          "The product response did not contain a product batch.",
        );
      }

      const nextProductCards = Array.from(
        nextBatch.children,
      );

      nextProductCards.forEach((card) => {
        productBatch.appendChild(card);
      });

      productBatch.dataset.nextOffset =
        nextBatch.dataset.nextOffset || "";

      productBatch.dataset.hasMore =
        nextBatch.dataset.hasMore || "false";

      if (!readHasMore(productBatch)) {
        loadMoreContainer.hidden = true;
      }
    } catch (error) {
      console.error("Could not load more products.", error);

      if (errorMessage) {
        errorMessage.hidden = false;
      }
    } finally {
      loading = false;
      loadMoreButton.disabled = false;
      loadMoreButton.textContent = "Show More";
    }
  };

  loadMoreButton.addEventListener(
    "click",
    loadMoreProducts,
  );
});