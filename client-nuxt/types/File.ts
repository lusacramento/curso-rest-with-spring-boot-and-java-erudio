export interface File {
  id: number;
  userId: number;
  fileName: string;
  fileDownloadUri: string;
  fileType: string;
  size: number;
  isPublic: boolean;
}
