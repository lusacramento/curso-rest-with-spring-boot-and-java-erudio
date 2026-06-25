const title = ref(" ");
export const useSettings = () => {
  const getTitle = computed(() => title.value);

  function setTitle(newTitle: string) {
    title.value = newTitle;
  }

  return { getTitle, setTitle };
};
